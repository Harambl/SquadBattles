package com.example.lab1.data

import androidx.room.*

@Entity(tableName = "player_team")
data class PlayerTeamEntity(
    @PrimaryKey val id: Int,
    val slot1Type: String,
    val slot1Name: String,
    val slot2Type: String,
    val slot2Name: String,
    val slot3Type: String,
    val slot3Name: String
)

@Entity(
    tableName = "saved_enemy_teams",
    indices = [Index(value = ["challengeId"])]
)
data class SavedEnemyTeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val challengeId: String?,
    val name: String,
    val type: String,
    val member1Type: String,
    val member1Name: String?,
    val member2Type: String,
    val member2Name: String?,
    val member3Type: String,
    val member3Name: String?
)