package com.hongmyeoun.goldcalc.model.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

enum class EventRaid(
    val boss: String,
) {
    EVENT(boss = Raid.Name.EVENT_RAID);
}

class EventRaidModel(character: Character?) {
    val event: Event = Event(character)
}

class Event(character: Character?) {
    var name = Raid.Name.EVENT_RAID
    var isChecked = character?.checkList?.event?.get(0)?.isCheck ?: false
    private val isCompanionModeSaved = character?.checkList?.event?.get(0)?.isCompanionMode ?: true
    var isGoldCheck by mutableStateOf(character?.checkList?.event?.get(0)?.isGoldCheck ?: false)

    private val getOnePhase = character?.checkList?.event?.get(0)?.phases?.get(0)

    val onePhase = PhaseInfo(
        raidName = name,
        initialCompanionMode = isCompanionModeSaved,
        phaseIndex = 0,
        difficulty = getOnePhase?.difficulty ?: Raid.Difficulty.KR_NORMAL,
        isClearCheck = getOnePhase?.isClear ?: false,
        moreCheck = getOnePhase?.mCheck ?: false,
        isChecked = isChecked,
        boundSeeMore = getOnePhase?.isBoundSeeMore ?: true
    )

    val isCompanionMode get() = onePhase.isCompanionMode

    val rawTradeableGold get() = onePhase.tradeableGold
    val rawBoundGold get() = onePhase.boundGold
    val rawTotalGold get() = onePhase.totalGold

    val tradeableGold get() = if (isGoldCheck) rawTradeableGold else 0
    val boundGold get() = if (isGoldCheck) rawBoundGold else 0
    var totalGold = if (isGoldCheck) rawTotalGold else 0

    fun totalGold() {
        onePhase.recalculate()
        totalGold = if (isGoldCheck) onePhase.totalGold else 0
    }

    fun onCompanionModeToggle() {
        onePhase.onCompanionModeToggle()
    }

    fun onShowChecked() {
        onePhase.onShowChecked()
    }
}
