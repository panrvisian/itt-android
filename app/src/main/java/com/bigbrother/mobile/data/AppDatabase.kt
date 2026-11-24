package com.bigbrother.mobile.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Query("SELECT * FROM `groups` ORDER BY CASE WHEN isSystem = 1 THEN 0 ELSE 1 END, sortOrder, name COLLATE NOCASE")
    fun observeAll(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM `groups`")
    suspend fun getAllOnce(): List<GroupEntity>

    @Query("SELECT * FROM `groups` WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): GroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: GroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<GroupEntity>)

    @Query("UPDATE `groups` SET name = :name WHERE id = :id")
    suspend fun rename(id: String, name: String)

    @Query("UPDATE `groups` SET colorArgb = :color WHERE id = :id")
    suspend fun updateColor(id: String, color: Int)

    @Query("UPDATE `groups` SET isDeleted = :deleted WHERE id = :id")
    suspend fun setDeleted(id: String, deleted: Boolean)

    @Query("UPDATE `groups` SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateSortOrder(id: String, sortOrder: Int)

    @Query("DELETE FROM `groups`")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(entity: GroupEntity)
}

@Dao
interface EventDao {
    @Query("SELECT * FROM `events` ORDER BY isDeleted, isFavorite DESC, sortOrder, name COLLATE NOCASE")
    fun observeAll(): Flow<List<EventEntity>>

    @Query("SELECT * FROM `events`")
    suspend fun getAllOnce(): List<EventEntity>

    @Query("SELECT * FROM `events` WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): EventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<EventEntity>)

    @Query("UPDATE `events` SET name = :name WHERE id = :id")
    suspend fun rename(id: String, name: String)

    @Query("UPDATE `events` SET groupId = :groupId WHERE id = :id")
    suspend fun move(id: String, groupId: String)

    @Query("UPDATE `events` SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE `events` SET isDeleted = :deleted WHERE id = :id")
    suspend fun setDeleted(id: String, deleted: Boolean)

    @Query("DELETE FROM `events`")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(entity: EventEntity)
}

@Dao
interface RecordDao {
    @Query("SELECT * FROM `records` ORDER BY startTime DESC")
    fun observeAll(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM `records`")
    suspend fun getAllOnce(): List<RecordEntity>

    @Query("SELECT * FROM `records` WHERE endTime IS NULL ORDER BY startTime")
    suspend fun getRunningOnce(): List<RecordEntity>

    @Query("SELECT * FROM `records` WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RecordEntity?

    @Query("SELECT COUNT(*) FROM `records` WHERE eventId = :eventId AND endTime IS NULL")
    suspend fun countRunningByEvent(eventId: String): Int

    @Query("SELECT COUNT(*) FROM `records` WHERE groupIdSnapshot = :groupId AND endTime IS NULL")
    suspend fun countRunningByGroup(groupId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<RecordEntity>)

    @Query("UPDATE `records` SET endTime = :endTime WHERE id = :id")
    suspend fun end(id: String, endTime: Long)

    @Query("UPDATE `records` SET endTime = :endTime WHERE endTime IS NULL")
    suspend fun endAllRunning(endTime: Long): Int

    @Query("UPDATE `records` SET noteText = :noteText WHERE id = :id")
    suspend fun updateNoteText(id: String, noteText: String)

    @Query("UPDATE `records` SET eventNameSnapshot = :name WHERE eventId = :eventId")
    suspend fun syncEventName(eventId: String, name: String)

    @Query("UPDATE `records` SET groupNameSnapshot = :name WHERE groupIdSnapshot = :groupId")
    suspend fun syncGroupName(groupId: String, name: String)

    @Query("UPDATE `records` SET groupColorArgbSnapshot = :color WHERE groupIdSnapshot = :groupId")
    suspend fun syncGroupColor(groupId: String, color: Int)

    @Query("UPDATE `records` SET groupIdSnapshot = :groupId, groupNameSnapshot = :groupName, groupColorArgbSnapshot = :groupColor WHERE eventId = :eventId")
    suspend fun syncEventGroup(eventId: String, groupId: String, groupName: String, groupColor: Int)

    @Query("DELETE FROM `records` WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM `records`")
    suspend fun deleteAll()
}

@Dao
interface NoteImageDao {
    @Query("SELECT * FROM `note_images` ORDER BY recordId, sortOrder, fileName")
    fun observeAll(): Flow<List<NoteImageEntity>>

    @Query("SELECT * FROM `note_images` WHERE recordId = :recordId ORDER BY sortOrder, fileName")
    suspend fun getByRecord(recordId: String): List<NoteImageEntity>

    @Query("SELECT * FROM `note_images`")
    suspend fun getAllOnce(): List<NoteImageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NoteImageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<NoteImageEntity>)

    @Query("DELETE FROM `note_images` WHERE recordId = :recordId")
    suspend fun deleteByRecord(recordId: String)

    @Query("DELETE FROM `note_images`")
    suspend fun deleteAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM `tasks` ORDER BY isCompleted ASC, priority DESC, createdTime DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM `tasks`")
    suspend fun getAllOnce(): List<TaskEntity>

    @Query("SELECT * FROM `tasks` WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<TaskEntity>)

    @Query("UPDATE `tasks` SET isCompleted = :completed, completedTime = :completedTime WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean, completedTime: Long?)

    @Query("DELETE FROM `tasks` WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM `tasks`")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(entity: TaskEntity)
}

@Database(
    entities = [GroupEntity::class, EventEntity::class, RecordEntity::class, NoteImageEntity::class, TaskEntity::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groups(): GroupDao
    abstract fun events(): EventDao
    abstract fun records(): RecordDao
    abstract fun noteImages(): NoteImageDao
    abstract fun tasks(): TaskDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE records ADD COLUMN noteText TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS note_images (" +
                        "id TEXT NOT NULL PRIMARY KEY, " +
                        "recordId TEXT NOT NULL, " +
                        "fileName TEXT NOT NULL, " +
                        "sortOrder INTEGER NOT NULL)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `tasks` (" +
                        "`id` TEXT NOT NULL PRIMARY KEY, " +
                        "`title` TEXT NOT NULL, " +
                        "`groupId` TEXT, " +
                        "`isCompleted` INTEGER NOT NULL DEFAULT 0, " +
                        "`createdTime` INTEGER NOT NULL, " +
                        "`completedTime` INTEGER, " +
                        "`priority` INTEGER NOT NULL DEFAULT 0)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `tasks`")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `tasks` (" +
                        "`id` TEXT NOT NULL PRIMARY KEY, " +
                        "`title` TEXT NOT NULL, " +
                        "`eventId` TEXT, " +
                        "`groupId` TEXT, " +
                        "`location` TEXT, " +
                        "`person` TEXT, " +
                        "`isCompleted` INTEGER NOT NULL DEFAULT 0, " +
                        "`createdTime` INTEGER NOT NULL, " +
                        "`completedTime` INTEGER, " +
                        "`priority` INTEGER NOT NULL DEFAULT 0, " +
                        "`taskType` TEXT NOT NULL DEFAULT 'Normal', " +
                        "`targetDateEpochDay` INTEGER)"
                )
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `tag` TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `records` ADD COLUMN `taskId` TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_records_startTime` ON `records` (`startTime`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_records_endTime` ON `records` (`endTime`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_records_eventId` ON `records` (`eventId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_records_taskId` ON `records` (`taskId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_note_images_recordId` ON `note_images` (`recordId`)")
            }
        }
    }
}
