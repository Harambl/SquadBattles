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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengesRepository @Inject constructor(
    private val api: ChallengesApiService,
    private val dao: ChallengeDao
) {
    fun getChallengesFlow(): Flow<List<Challenge>> =
        dao.getAllChallengesFlow().map { entities ->
            entities.map { entity ->
                Challenge(
                    id = entity.challenge.id,
                    name = entity.challenge.name,
                    type = ChallengeType.valueOf(entity.challenge.type),
                    description = entity.challenge.description,
                    members = entity.members.map { member ->
                        ChallengeMember(
                            heroClass = member.heroClass,
                            name = member.name
                        )
                    }
                )
            }
        }

    suspend fun getLastUpdateTime(): Long? = dao.getLastUpdateTime()

    suspend fun syncChallenges(maxRetries: Int = 3): NetworkResult<Unit> {
        var attempts = 0

        while (attempts < maxRetries) {
            try {
                val response = api.getChallenges()
                val timestamp = System.currentTimeMillis()

                val localChallenges = response.challenges.map { challenge ->
                    ChallengeWithMembers(
                        challenge = ChallengeEntity(
                            id = challenge.id,
                            name = challenge.name,
                            type = challenge.type.name,
                            description = challenge.description,
                            lastUpdated = timestamp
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