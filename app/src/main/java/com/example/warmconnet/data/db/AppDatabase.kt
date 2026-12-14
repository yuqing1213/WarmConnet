package com.example.warmconnet.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfile::class,
        TaskFlow::class,
        FlowStep::class,
        InteractionEvent::class,
        ScamCheckLogEntity::class,
        ConsentLogEntity::class,
        PracticeSessionEntity::class,
        FamilyMemberEntity::class,
        HelpRequestEntity::class,
        VoiceClipEntity::class,
        FamilyVoicePromptEntity::class,
        LearningRecordEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun taskFlowDao(): TaskFlowDao
    abstract fun flowStepDao(): FlowStepDao
    abstract fun interactionEventDao(): InteractionEventDao
    abstract fun scamCheckLogDao(): ScamCheckLogDao
    abstract fun consentLogDao(): ConsentLogDao
    abstract fun practiceSessionDao(): PracticeSessionDao
    abstract fun familyMemberDao(): FamilyMemberDao
    abstract fun helpRequestDao(): HelpRequestDao
    abstract fun voiceClipDao(): VoiceClipDao
    abstract fun familyVoicePromptDao(): FamilyVoicePromptDao
    abstract fun learningRecordDao(): LearningRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `scam_check_log` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profile_id` INTEGER NOT NULL,
                        `source` TEXT NOT NULL,
                        `domain` TEXT NOT NULL,
                        `url_hash` TEXT NOT NULL,
                        `risk_level` TEXT NOT NULL,
                        `user_action` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `consent_log` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profile_id` INTEGER NOT NULL,
                        `type` TEXT NOT NULL,
                        `granted` INTEGER NOT NULL,
                        `ts` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `practice_session` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `flow_id` INTEGER NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `error_count` INTEGER NOT NULL,
                        `used_home_btn` INTEGER NOT NULL,
                        `started_at` INTEGER NOT NULL,
                        `completed_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `family_member` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `relationship` TEXT NOT NULL,
                        `phone_number` TEXT NOT NULL,
                        `is_primary` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `help_request` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profile_id` INTEGER NOT NULL,
                        `member_id` INTEGER NOT NULL,
                        `description` TEXT NOT NULL,
                        `screenshot_path` TEXT,
                        `audio_path` TEXT,
                        `status` TEXT NOT NULL,
                        `expires_at` INTEGER NOT NULL,
                        `created_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `voice_clip` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `request_id` INTEGER NOT NULL,
                        `file_path` TEXT NOT NULL,
                        `duration_ms` INTEGER NOT NULL,
                        `created_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE help_request ADD COLUMN reply_text TEXT")
                db.execSQL("ALTER TABLE help_request ADD COLUMN reply_audio_path TEXT")
                db.execSQL("ALTER TABLE help_request ADD COLUMN annotated_screenshot_path TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `family_voice_prompt` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `phrase_key` TEXT NOT NULL,
                        `phrase_text` TEXT NOT NULL,
                        `audio_path` TEXT NOT NULL,
                        `context` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE practice_session ADD COLUMN start_location TEXT NOT NULL DEFAULT '大廳入口'")
                db.execSQL("ALTER TABLE practice_session ADD COLUMN destination TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE practice_session ADD COLUMN total_steps INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE practice_session ADD COLUMN completed_steps INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE practice_session ADD COLUMN exited_midway INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `learning_record` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `course_id` INTEGER NOT NULL,
                        `course_name` TEXT NOT NULL,
                        `learning_mode` TEXT NOT NULL,
                        `completed_at` INTEGER NOT NULL,
                        `correct_count` INTEGER NOT NULL,
                        `error_count` INTEGER NOT NULL,
                        `hint_count` INTEGER NOT NULL,
                        `first_try_accuracy` REAL NOT NULL,
                        `is_independent` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "warmconnect_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dbInstance = INSTANCE
                                dbInstance?.familyMemberDao()?.insertMember(
                                    FamilyMemberEntity(name = "小美", relationship = "女兒", phoneNumber = "0912-345-678", isPrimary = true)
                                )
                                dbInstance?.familyMemberDao()?.insertMember(
                                    FamilyMemberEntity(name = "志明", relationship = "兒子", phoneNumber = "0987-654-321", isPrimary = false)
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}