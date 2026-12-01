package com.example.lab1.data

import androidx.room.*

data class ChallengeWithMembers(
    @Embedded val challenge: ChallengeEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "challengeId"
    )
    val members: List<ChallengeMemberEntity>
)

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val description: String,
    val lastUpdated: Long
)

@Entity(
    tableName = "challenge_members",
    indices = [Index(value = ["challengeId"])],
    foreignKeys = [ForeignKey(
        entity = ChallengeEntity::class,
        parentColumns = ["id"],
        childColumns = ["challengeId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ChallengeMemberEntity(
    @PrimaryKey(autoGenerate = true) val memberId: Int = 0,
    val challengeId: String,
    val heroClass: String,
    val name: String?
)