package com.example.lab1.data

import com.example.lab1.data.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao
) {
    suspend fun registerProfile(nickname: String): Result<Long> {
        if (nickname.isBlank()) return Result.failure(IllegalArgumentException("Ник не может быть пустым"))
        if (profileDao.findProfileByNickname(nickname) != null) {
            return Result.failure(IllegalStateException("Пользователь с таким ником уже существует"))
        }
        val id = profileDao.insertProfile(ProfileEntity(nickname = nickname))
        return Result.success(id)
    }

    suspend fun loginByNickname(nickname: String): ProfileEntity? {
        return profileDao.findProfileByNickname(nickname)
    }

    fun getProfileFlow(profileId: Int): Flow<ProfileEntity?> = profileDao.getProfileFlow(profileId)

    fun getProfileWithPreset(profileId: Long): Flow<ProfileWithActivePreset?> =
        profileDao.getProfileWithActivePreset(profileId)

    fun getCustomPresetsFlow(profileId: Int): Flow<List<CustomPresetEntity>> =
        profileDao.getCustomPresetsFlow(profileId)

    suspend fun setActivePreset(profileId: Long, presetId: Long) {
        profileDao.setActivePreset(profileId, presetId)
    }

    suspend fun saveActivePreset(
        profileId: Long,
        name: String,
        members: List<Pair<String, String>>
    ): Long {
        val preset = CustomPresetEntity(
            profileId = profileId,
            name = name,
            member1Type = members.getOrNull(0)?.first ?: "",
            member1Name = members.getOrNull(0)?.second ?: "",
            member2Type = members.getOrNull(1)?.first ?: "",
            member2Name = members.getOrNull(1)?.second ?: "",
            member3Type = members.getOrNull(2)?.first ?: "",
            member3Name = members.getOrNull(2)?.second ?: ""
        )
        val presetId = profileDao.insertCustomPreset(preset)
        profileDao.setActivePreset(profileId, presetId)
        return presetId
    }

    suspend fun recordBattleResult(profileId: Long, won: Boolean) {
        if (won) profileDao.incrementWins(profileId)
        else profileDao.incrementLosses(profileId)
    }

    fun getProfileStatsFlow(profileId: Long): Flow<ProfileStats?> =
        profileDao.getProfileStatsFlow(profileId)
}