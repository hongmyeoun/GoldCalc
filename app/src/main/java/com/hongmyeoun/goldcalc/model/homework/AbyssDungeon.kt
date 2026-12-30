package com.hongmyeoun.goldcalc.model.homework

import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

enum class AbyssDungeon(
    val boss: String,
) {
    CATHEDRAL(boss = Raid.Name.CATHEDRAL);
}

class AbyssDungeonModel(character: Character?) {
    val cathedral: Cathedral = Cathedral(character)
}

class Cathedral(character: Character?) {
    val name = Raid.Name.CATHEDRAL
    var isChecked = character?.checkList?.abyssDungeon?.get(0)?.isCheck ?: false
    private val isCompanionModeSaved = character?.checkList?.abyssDungeon?.get(0)?.isCompanionMode ?: true

    private val getOnePhase = character?.checkList?.abyssDungeon?.get(0)?.phases?.get(0)
    private val getTwoPhase = character?.checkList?.abyssDungeon?.get(0)?.phases?.get(1)

    val onePhase = PhaseInfo(
        raidName = name,
        initialCompanionMode = isCompanionModeSaved,
        phaseIndex = 0,
        difficulty = getOnePhase?.difficulty ?: if (isCompanionModeSaved) Raid.Difficulty.KR_NORMAL else Raid.Difficulty.KR_HARD,
        isClearCheck = getOnePhase?.isClear ?: false,
        moreCheck = getOnePhase?.mCheck ?: false,
        isChecked = isChecked,
        boundSeeMore = getOnePhase?.isBoundSeeMore ?: true
    )

    val twoPhase = PhaseInfo(
        raidName = name,
        initialCompanionMode = isCompanionModeSaved,
        phaseIndex = 1,
        difficulty = getTwoPhase?.difficulty ?: if (isCompanionModeSaved) Raid.Difficulty.KR_NORMAL else Raid.Difficulty.KR_HARD,
        isClearCheck = getTwoPhase?.isClear ?: false,
        moreCheck = getTwoPhase?.mCheck ?: false,
        isChecked = isChecked,
        boundSeeMore = getTwoPhase?.isBoundSeeMore ?: true
    )

    val isCompanionMode get() = onePhase.isCompanionMode

    val tradeableGold get() = onePhase.tradeableGold + twoPhase.tradeableGold
    val boundGold get() = onePhase.boundGold + twoPhase.boundGold
    val totalGold get() = onePhase.totalGold + twoPhase.totalGold

    fun totalGold() {
        onePhase.recalculate()
        twoPhase.recalculate()
    }

    fun onCompanionModeToggle() {
        onePhase.onCompanionModeToggle()
        twoPhase.onCompanionModeToggle()
    }

    fun onShowChecked() {
        onePhase.onShowChecked()
        twoPhase.onShowChecked()
    }
}
