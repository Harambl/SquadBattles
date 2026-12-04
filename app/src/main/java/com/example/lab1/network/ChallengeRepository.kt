package com.example.lab1.network

import retrofit2.HttpException
import java.io.IOException
import kotlinx.coroutines.delay
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds
import com.example.lab1.data.ChallengeDao
import com.example.lab1.data.ChallengeEntity
import com.example.lab1.data.ChallengeMemberEntity
import com.example.lab1.data.ChallengeWithMembers
import com.example.lab1.data.PlayerTeamEntity
import com.example.lab1.data.SavedEnemyTeamEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepository @Inject constructor(
    private val api: ChallengesApiService,
    private val dao: ChallengeDao
) {
    fun getChallengesFlow(): Flow<List<ChallengeWithMembers>> =
        dao.getAllChallengesFlow()

    fun getChallengesByTypeFlow(type: String): Flow<List<ChallengeWithMembers>> =
        dao.getChallengesByTypeFlow(type)

    suspend fun getLastUpdateTime(): Long? = dao.getLastUpdateTime()

    suspend fun syncChallenges(maxRetries: Int = 3): NetworkResult<Unit> {
        var attempts = 0

        while (attempts < maxRetries) {
            try {
                val response = api.getChallenges()

                dao.deleteAllChallengeMembers()
                dao.deleteAllChallenges()


                val baseTimestamp = System.currentTimeMillis()

                val localChallenges = response.challenges.mapIndexed { index, challenge ->
                    ChallengeWithMembers(
                        challenge = ChallengeEntity(
                            id = challenge.id,
                            name = challenge.name,
                            type = challenge.type.name,
                            description = challenge.description,
                            lastUpdated = baseTimestamp + index
                        ),
                        members = challenge.members.map { member ->
                            ChallengeMemberEntity(
                                challengeId = challenge.id,
                                heroClass = member.heroClass,
                                name = member.name
                            )
                        }
                    )
                }

                dao.insertChallengesWithMembers(localChallenges)
                return NetworkResult.Success(Unit)

            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                attempts++
                if (attempts >= maxRetries) {
                    return NetworkResult.Error(
                        "Нет подключения к интернету",
                        isRetryable = true
                    )
                }
                delay((2000L * attempts).milliseconds)
            } catch (e: HttpException) {
                val retryable = e.code() in 500..599
                return NetworkResult.Error(
                    "Ошибка сервера: ${e.code()}",
                    isRetryable = retryable
                )
            } catch (e: Exception) {
                return NetworkResult.Error(
                    "Неизвестная ошибка: ${e.message}",
                    isRetryable = false
                )
            }
        }

        return NetworkResult.Error(
            "Превышено количество попыток",
            isRetryable = true
        )
    }

    fun getPlayerTeamFlow(): Flow<PlayerTeamEntity?> = dao.getPlayerTeamFlow()

    suspend fun savePlayerTeam(team: PlayerTeamEntity) {
        dao.savePlayerTeam(team)
    }

    fun getFavoriteTeamsFlow(): Flow<List<SavedEnemyTeamEntity>> =
        dao.getFavoriteTeamsFlow()

    suspend fun toggleFavoriteChallenge(
        challengeId: String,
        name: String,
        type: String,
        members: List<Pair<String, String?>>
    ) {
        dao.toggleFavoriteChallenge(
            challengeId = challengeId,
            name = name,
            type = type,
            member1Type = members.getOrNull(0)?.first ?: "",
            member1Name = members.getOrNull(0)?.second,
            member2Type = members.getOrNull(1)?.first ?: "",
            member2Name = members.getOrNull(1)?.second,
            member3Type = members.getOrNull(2)?.first ?: "",
            member3Name = members.getOrNull(2)?.second
        )
    }

    suspend fun toggleFavoriteLocalTeam(
        name: String,
        members: List<Pair<String, String?>>
    ) {
        dao.toggleFavoriteLocalTeam(
            name = name,
            member1Type = members.getOrNull(0)?.first ?: "",
            member1Name = members.getOrNull(0)?.second,
            member2Type = members.getOrNull(1)?.first ?: "",
            member2Name = members.getOrNull(1)?.second,
            member3Type = members.getOrNull(2)?.first ?: "",
            member3Name = members.getOrNull(2)?.second
        )
    }
}

sealed class NetworkResult<out T> {
    object Loading : NetworkResult<Nothing>()
    object Idle : NetworkResult<Nothing>()
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(
        val message: String,
        val isRetryable: Boolean,
        val errorType: ErrorType = ErrorType.UNKNOWN
    ) : NetworkResult<Nothing>()
}

enum class ErrorType {
    NETWORK,
    SERVER,
    PARSING,
    UNKNOWN
}