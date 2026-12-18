package com.bigbrother.mobile

import android.content.Context
import androidx.room.Room
import com.bigbrother.mobile.data.AppDatabase
import com.bigbrother.mobile.data.AppRepository
import com.bigbrother.mobile.data.FamilySyncManager
import com.bigbrother.mobile.data.FamilySyncStore
import com.bigbrother.mobile.data.SettingsStore
import com.bigbrother.mobile.widget.QuickEventWidgetProvider

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val settingsStore = SettingsStore(appContext)
    val familySyncStore = FamilySyncStore(appContext)

    val database: AppDatabase by lazy {
        try {
            Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                "big_brother_mobile.db"
            ).addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6
            )
            .fallbackToDestructiveMigrationOnDowngrade(true)
            .build()
        } catch (e: Throwable) {
            e.printStackTrace()
            Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                "big_brother_mobile.db"
            )
            .fallbackToDestructiveMigration(true)
            .build()
        }
    }

    val repository = AppRepository(
        context = appContext,
        database = database,
        settingsStore = settingsStore,
        onDataChanged = { QuickEventWidgetProvider.requestRefresh(appContext) }
    )

    val familySyncManager by lazy {
        FamilySyncManager(
            context = appContext,
            repository = repository,
            store = familySyncStore
        )
    }
}
