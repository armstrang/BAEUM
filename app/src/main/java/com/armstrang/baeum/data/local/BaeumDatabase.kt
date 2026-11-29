package com.armstrang.baeum.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Registry of explicit schema migrations. Empty while the schema is at v1. */
/** Current Room schema version. Bump together with a new Migration + schema JSON. */
const val BAEUM_DB_VERSION = 1

object BaeumMigrations {
    val ALL: Array<androidx.room.migration.Migration> = emptyArray()
}

@Database(
    entities = [
        VocabEntity::class,
        ReviewLogEntity::class,
        QuizRecordEntity::class,
        SpeakingSessionEntity::class,
        ExamAttemptEntity::class,
        DailyStudyEntity::class,
        GrammarBookmarkEntity::class
    ],
    version = BAEUM_DB_VERSION,
    exportSchema = true
)
abstract class BaeumDatabase : RoomDatabase() {
    abstract fun vocabDao(): VocabDao
    abstract fun reviewLogDao(): ReviewLogDao
    abstract fun quizRecordDao(): QuizRecordDao
    abstract fun speakingSessionDao(): SpeakingSessionDao
    abstract fun examAttemptDao(): ExamAttemptDao
    abstract fun dailyStudyDao(): DailyStudyDao
    abstract fun grammarBookmarkDao(): GrammarBookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: BaeumDatabase? = null

        fun getInstance(context: Context): BaeumDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaeumDatabase::class.java,
                    "baeum_korean_learning.db"
                )
                    // No destructive fallback: user progress must survive app updates.
                    // When bumping `version`, add a Migration to BaeumMigrations
                    // and commit the new schema JSON in app/schemas/ (RoomSchemaGuardTest enforces both).
                    .addMigrations(*BaeumMigrations.ALL)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
