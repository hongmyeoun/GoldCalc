package com.hongmyeoun.goldcalc.model.homework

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

    val tradeableGold get() = onePhase.tradeableGold
    val boundGold get() = onePhase.boundGold
    var totalGold = onePhase.totalGold

    fun totalGold() {
        onePhase.recalculate()
        totalGold = onePhase.totalGold
    }

    fun onCompanionModeToggle() {
        onePhase.onCompanionModeToggle()
    }

    fun onShowChecked() {
        onePhase.onShowChecked()
    }
}
