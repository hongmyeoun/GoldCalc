package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hongmyeoun.goldcalc.model.constants.raid.RaidClearRewardData
import com.hongmyeoun.goldcalc.model.constants.raid.RaidRewardDialogUiState

class RaidRewardVM(
    private val raidName: String,
    initialCompanionMode: Boolean
) {
    var isCompanionMode by mutableStateOf(initialCompanionMode)
        private set

    var selectedDifficulty by mutableStateOf("")
        private set

    val uiState: RaidRewardDialogUiState
        get() {
            val state = RaidClearRewardData.getDialogUiState(raidName, isCompanionMode, selectedDifficulty)
            if (selectedDifficulty.isEmpty() || selectedDifficulty !in state.availableDifficulties) {
                selectedDifficulty = state.selectedDifficulty
            }
            return state
        }

    fun selectMode(companionMode: Boolean) {
        if (isCompanionMode != companionMode) {
            isCompanionMode = companionMode
            selectedDifficulty = ""
        }
    }

    fun selectDifficulty(difficulty: String) {
        selectedDifficulty = difficulty
    }
}
