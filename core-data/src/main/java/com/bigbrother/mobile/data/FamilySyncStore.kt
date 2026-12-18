package com.bigbrother.mobile.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.familySyncDataStore by preferencesDataStore("family_sync")

/**
 * 家庭看板自动同步配置。
 * 覆写 [toString] 屏蔽令牌明文，防止意外出现在日志或崩溃堆栈中。
 */
data class FamilySyncConfig(
    val autoSyncEnabled: Boolean = false,
    val token: String = "",
    val lastSuccessAtMillis: Long? = null
) {
    override fun toString(): String =
        "FamilySyncConfig(autoSyncEnabled=$autoSyncEnabled, hasToken=${token.isNotBlank()}, lastSuccessAtMillis=$lastSuccessAtMillis)"
}

interface TokenCipher {
    fun encrypt(plainText: String): String
    fun decrypt(stored: String): String
}

/**
 * 使用 Android Keystore AES-256-GCM 加密持久化同步令牌。
 * 解密失败时安全返回空串，避免恢复到其他设备后崩溃。
 */
class AndroidKeyStoreTokenCipher(
    private val keyAlias: String = DEFAULT_KEY_ALIAS
) : TokenCipher {

    override fun encrypt(plainText: String): String {
        if (plainText.isBlank()) return ""
        return runCatching {
            val secretKey = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val encoder = Base64.getEncoder()
            "$VERSION_PREFIX:${encoder.encodeToString(iv)}:${encoder.encodeToString(encrypted)}"
        }.getOrDefault("")
    }

    override fun decrypt(stored: String): String {
        if (stored.isBlank()) return ""
        return runCatching {
            val parts = stored.split(':')
            if (parts.size != 3 || parts[0] != VERSION_PREFIX) return ""
            val decoder = Base64.getDecoder()
            val iv = decoder.decode(parts[1])
            val cipherBytes = decoder.decode(parts[2])
            val secretKey = getExistingKey() ?: return ""
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        }.getOrDefault("")
    }

    private fun getExistingKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        return keyStore.getKey(keyAlias, null) as? SecretKey
    }

    private fun getOrCreateKey(): SecretKey {
        getExistingKey()?.let { return it }
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val DEFAULT_KEY_ALIAS = "itt_family_sync_token_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val VERSION_PREFIX = "v1"
        private const val GCM_TAG_LENGTH_BITS = 128
    }
}

object FamilySyncPolicy {
    const val BACKGROUND_SYNC_INTERVAL_MS = 60L * 60L * 1000L
    const val PERIODIC_SYNC_HOURS = 6L

    fun canSendRequest(config: FamilySyncConfig): Boolean =
        config.autoSyncEnabled && config.token.isNotBlank()

    fun shouldTriggerBackgroundCatchUp(config: FamilySyncConfig, nowMillis: Long): Boolean {
        if (!canSendRequest(config)) return false
        val lastSuccess = config.lastSuccessAtMillis ?: return true
        return nowMillis - lastSuccess >= BACKGROUND_SYNC_INTERVAL_MS
    }
}

interface FamilySyncConfigRepository {
    val flow: Flow<FamilySyncConfig>
    suspend fun getConfig(): FamilySyncConfig
    suspend fun setAutoSyncEnabled(enabled: Boolean)
    suspend fun setToken(token: String)
    suspend fun recordSuccess(timestampMillis: Long)
}

class FamilySyncStore(
    private val context: Context,
    private val tokenCipher: TokenCipher = AndroidKeyStoreTokenCipher()
) : FamilySyncConfigRepository {
    private val ds = context.familySyncDataStore

    override val flow: Flow<FamilySyncConfig> = ds.data.map { pref ->
        val enabled = pref[KEY_AUTO_SYNC_ENABLED] ?: false
        val encryptedToken = pref[KEY_TOKEN_CIPHERTEXT].orEmpty()
        val token = tokenCipher.decrypt(encryptedToken).trim()
        val lastSuccess = pref[KEY_LAST_SUCCESS_AT_MS]
        FamilySyncConfig(
            autoSyncEnabled = enabled,
            token = token,
            lastSuccessAtMillis = lastSuccess
        )
    }

    override suspend fun getConfig(): FamilySyncConfig = flow.first()

    override suspend fun setAutoSyncEnabled(enabled: Boolean) {
        ds.edit { pref ->
            pref[KEY_AUTO_SYNC_ENABLED] = enabled
        }
    }

    override suspend fun setToken(token: String) {
        val cleaned = token.trim()
        ds.edit { pref ->
            if (cleaned.isEmpty()) {
                pref.remove(KEY_TOKEN_CIPHERTEXT)
            } else {
                pref[KEY_TOKEN_CIPHERTEXT] = tokenCipher.encrypt(cleaned)
            }
        }
    }

    override suspend fun recordSuccess(timestampMillis: Long) {
        ds.edit { pref ->
            pref[KEY_LAST_SUCCESS_AT_MS] = timestampMillis
        }
    }

    companion object {
        private val KEY_AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        private val KEY_TOKEN_CIPHERTEXT = stringPreferencesKey("token_ciphertext")
        private val KEY_LAST_SUCCESS_AT_MS = longPreferencesKey("last_success_at_ms")
    }
}
