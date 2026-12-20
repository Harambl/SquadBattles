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
                challengeId TEXT,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                `member1Type` TEXT NOT NULL,
                `member1Name` TEXT,
                `member2Type` TEXT NOT NULL,
                `member2Name` TEXT,
                `member3Type` TEXT NOT NULL,
                `member3Name` TEXT
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS index_saved_enemy_teams_challengeId ON saved_enemy_teams(challengeId)")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE player_team")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `profiles` (
                `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                `nickname` TEXT NOT NULL,
                `activePresetId` INTEGER
            )
        """)
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `custom_preset_teams` (
                `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                `profileId` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `member1Type` TEXT NOT NULL,
                `member1Name` TEXT NOT NULL,
                `member2Type` TEXT NOT NULL,
                `member2Name` TEXT NOT NULL,
                `member3Type` TEXT NOT NULL,
                `member3Name` TEXT NOT NULL,
                FOREIGN KEY(`profileId`) REFERENCES `profiles`(`id`) ON DELETE CASCADE
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_custom_preset_teams_profileId` ON `custom_preset_teams`(`profileId`)")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE profiles ADD COLUMN wins INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE profiles ADD COLUMN losses INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE profiles ADD COLUMN totalMatches INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE saved_enemy_teams ADD COLUMN createdAt INTEGER NOT NULL")
        db.execSQL("ALTER TABLE custom_preset_teams ADD COLUMN createdAt INTEGER NOT NULL")
    }
}