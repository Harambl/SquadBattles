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
    @Query("SELECT * FROM challenges ORDER BY name ASC")
    fun getAllChallengesFlow(): Flow<List<ChallengeWithMembers>>

    @Transaction
    @Query("SELECT * FROM challenges WHERE type = :type ORDER BY name ASC")
    fun getChallengesByTypeFlow(type: String): Flow<List<ChallengeWithMembers>>

    @Query("SELECT MAX(lastUpdated) FROM challenges")
    suspend fun getLastUpdateTime(): Long?

    @Query("DELETE FROM challenges")
    suspend fun deleteAllChallenges()

    @Transaction
    suspend fun syncChallenges(newChallenges: List<ChallengeWithMembers>) {
        deleteAllChallengeMembers()
        deleteAllChallenges()
        for (item in newChallenges) {
            insertChallenge(item.challenge)
            insertChallengeMembers(item.members)
        }
    }

    @Transaction
    suspend fun insertChallengesWithMembers(challenges: List<ChallengeWithMembers>) {
        for (item in challenges) {
            insertChallenge(item.challenge)
            insertChallengeMembers(item.members)
        }
    }

    @Query("DELETE FROM challenge_members")
    suspend fun deleteAllChallengeMembers()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFavoriteTeam(team: SavedEnemyTeamEntity): Long

    @Query("SELECT * FROM saved_enemy_teams ORDER BY name ASC")
    fun getAllFavoritesFlow(): Flow<List<SavedEnemyTeamEntity>>

    @Query("SELECT * FROM saved_enemy_teams WHERE type = :type ORDER BY name ASC")
    fun getFavoritesByTypeFlow(type: String): Flow<List<SavedEnemyTeamEntity>>

    @Query("DELETE FROM saved_enemy_teams WHERE id = :teamId")
    suspend fun removeFavoriteTeam(teamId: Int)

    @Query("SELECT id FROM saved_enemy_teams WHERE challengeId = :challengeId LIMIT 1")
    suspend fun getFavoriteIdByChallengeId(challengeId: String): Int?

    @Query("SELECT id FROM saved_enemy_teams WHERE name = :name AND challengeId IS NULL LIMIT 1")
    suspend fun getFavoriteIdByName(name: String): Int?

    @Transaction
    suspend fun toggleFavoriteChallenge(
        challengeId: String,
        name: String,
        type: String,
        member1Type: String,
        member1Name: String?,
        member2Type: String,
        member2Name: String?,
        member3Type: String,
        member3Name: String?
    ) {
        val existingId = getFavoriteIdByChallengeId(challengeId)
        if (existingId != null) {
            removeFavoriteTeam(existingId)
        } else {
            saveFavoriteTeam(
                SavedEnemyTeamEntity(
                    challengeId = challengeId,
                    name = name,
                    type = type,
                    member1Type = member1Type,
                    member1Name = member1Name,
                    member2Type = member2Type,
                    member2Name = member2Name,
                    member3Type = member3Type,
                    member3Name = member3Name
                )
            )
        }
    }

    @Transaction
    suspend fun toggleFavoriteLocalTeam(
        name: String,
        member1Type: String,
        member1Name: String?,
        member2Type: String,
        member2Name: String?,
        member3Type: String,
        member3Name: String?
    ) {
        val existingId = getFavoriteIdByName(name)
        if (existingId != null) {
            removeFavoriteTeam(existingId)
        } else {
            saveFavoriteTeam(
                SavedEnemyTeamEntity(
                    challengeId = null,
                    name = name,
                    type = "local",
                    member1Type = member1Type,
                    member1Name = member1Name,
                    member2Type = member2Type,
                    member2Name = member2Name,
                    member3Type = member3Type,
                    member3Name = member3Name
                )
            )
        }
    }
}