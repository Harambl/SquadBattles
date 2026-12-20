package com.example.lab1.ui.states

import com.example.lab1.data.ProfileStats

data class BattleUiState(
    val team1: List<HeroUiState> = emptyList(),
    val team2: List<HeroUiState> = emptyList(),
    val currentTeam1Index: Int = 0,
    val currentTeam2Index: Int = 0,
    val isTeam1Turn: Boolean = true,
    val winnerMessage: String? = null,
    val battleLog: String = "",
    val winnerIsTeam1: Boolean? = null,
    val battleResultRecorded: Boolean = false,
    val showTeam1Details: Boolean = false,
    val showTeam2Details: Boolean = false,
    val profileStats: ProfileStats? = null,
    val statsDelta: StatsDelta? = null
)

data class StatsDelta(val wins: Int, val losses: Int, val total: Int)