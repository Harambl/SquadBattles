package com.example.lab1.data

import androidx.room.*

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
    val member3Name: String?,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    val activePresetId: Int? = null,
    val wins: Int = 0,
    val losses: Int = 0,
    val totalMatches: Int = 0
)

@Entity(
    tableName = "custom_preset_teams",
    indices = [Index(value = ["profileId"])],
    foreignKeys = [ForeignKey(
        entity = ProfileEntity::class,
        parentColumns = ["id"],
        childColumns = ["profileId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class CustomPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileId: Long,
    val name: String,
    val member1Type: String,
    val member1Name: String,
    val member2Type: String,
    val member2Name: String,
    val member3Type: String,
    val member3Name: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class ProfileWithActivePreset(
    @Embedded val profile: ProfileEntity,
    @Relation(
        parentColumn = "activePresetId",
        entityColumn = "id"
    )
    val activePreset: CustomPresetEntity?
)

data class ProfileStats(
    val wins: Int,
    val losses: Int,
    val totalMatches: Int
)