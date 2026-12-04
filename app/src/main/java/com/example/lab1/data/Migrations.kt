package com.example.lab1.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE challenges ADD COLUMN lastUpdated INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS player_team (
                id INTEGER NOT NULL PRIMARY KEY,
                slot1Type TEXT NOT NULL,
                slot1Name TEXT NOT NULL,
                slot2Type TEXT NOT NULL,
                slot2Name TEXT NOT NULL,
                slot3Type TEXT NOT NULL,
                slot3Name TEXT NOT NULL
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS saved_enemy_teams (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                challengeId TEXT NOT NULL,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                isFavorite INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS index_saved_enemy_teams_challengeId ON saved_enemy_teams(challengeId)")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `saved_enemy_teams_new` (
                `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                `challengeId` TEXT,
                `name` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                `member1Type` TEXT NOT NULL,
                `member1Name` TEXT,
                `member2Type` TEXT NOT NULL,
                `member2Name` TEXT,
                `member3Type` TEXT NOT NULL,
                `member3Name` TEXT
            )
        """)

        db.execSQL("""
            INSERT INTO `saved_enemy_teams_new` 
                (`id`, `challengeId`, `name`, `type`, 
                 `member1Type`, `member1Name`, 
                 `member2Type`, `member2Name`, 
                 `member3Type`, `member3Name`)
            SELECT 
                `id`, `challengeId`, `name`, `type`,
                '', '', '', '', '', ''
            FROM `saved_enemy_teams`
        """)

        db.execSQL("DROP TABLE `saved_enemy_teams`")

        db.execSQL("ALTER TABLE `saved_enemy_teams_new` RENAME TO `saved_enemy_teams`")

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS `index_saved_enemy_teams_challengeId` 
            ON `saved_enemy_teams` (`challengeId`)
        """)
    }
}