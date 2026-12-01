package com.example.lab1.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ChallengeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallengeMembers(members: List<ChallengeMemberEntity>)

    @Transaction
    suspend fun insertChallengesWithMembers(challenges: List<ChallengeWithMembers>) {
        challenges.forEach { challengeWithMembers ->
            insertChallenge(challengeWithMembers.challenge)
            insertChallengeMembers(challengeWithMembers.members)
        }
    }

    @Transaction
    @Query("SELECT * FROM challenges ORDER BY lastUpdated DESC")
    fun getAllChallengesFlow(): Flow<List<ChallengeWithMembers>>

    @Query("SELECT * FROM challenges WHERE type = :type ORDER BY name ASC")
    fun getChallengesByTypeFlow(type: String): Flow<List<ChallengeWithMembers>>

    @Query("SELECT MAX(lastUpdated) FROM challenges")
    suspend fun getLastUpdateTime(): Long?
}