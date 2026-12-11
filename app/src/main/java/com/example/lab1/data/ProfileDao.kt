package com.example.lab1.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Query("SELECT * FROM profiles WHERE nickname = :nickname LIMIT 1")
    suspend fun findProfileByNickname(nickname: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE id = :profileId")
    fun getProfileFlow(profileId: Int): Flow<ProfileEntity?>

    @Transaction
    @Query("SELECT * FROM profiles WHERE id = :profileId")
    fun getProfileWithActivePreset(profileId: Long): Flow<ProfileWithActivePreset?>

    @Query("UPDATE profiles SET activePresetId = :presetId WHERE id = :profileId")
    suspend fun setActivePreset(profileId: Long, presetId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomPreset(preset: CustomPresetEntity): Long

    @Query("SELECT * FROM custom_preset_teams WHERE profileId = :profileId ORDER BY name ASC")
    fun getCustomPresetsFlow(profileId: Int): Flow<List<CustomPresetEntity>>

    @Query("DELETE FROM custom_preset_teams WHERE id = :presetId")
    suspend fun deleteCustomPreset(presetId: Int)
}