package com.example.lab1.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ChallengeType {
    @SerialName("regular")
    REGULAR,

    @SerialName("boss")
    BOSS
}

@Serializable
data class ChallengesResponse(
    val challenges: List<Challenge>
)

@Serializable
data class Challenge(
    val id: String,
    val name: String,
    val type: ChallengeType,
    val description: String,
    val members: List<ChallengeMember>,
)

@Serializable
data class ChallengeMember(
    val heroClass: String,
    val name: String? = null
)