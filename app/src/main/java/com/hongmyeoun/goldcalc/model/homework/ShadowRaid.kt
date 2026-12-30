package com.hongmyeoun.goldcalc.model.homework

import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

enum class ShadowRaid (
    val boss: String,
) {
    SERCA(boss = Raid.Name.SERCA),
    BELGARDIN(boss = Raid.Name.BELGARDIN);
}

class ShadowRaidModel(character: Character?) {
    val serca: Serca = Serca(character)
    val belgardin: Belgardin = Belgardin(character)
}

class Serca(character: Character?) {
    val name = Raid.Name.SERCA
    val isChecked = character?.checkList?.shadow?.get(0)?.isCheck ?: false
    private val isCompanionModeSaved = character?.checkList?.shadow?.get(0)?.isCompanionMode ?: true

    private val getOnePhase = character?.checkList?.shadow?.get(0)?.phases?.get(0)
    private val getTwoPhase = character?.checkList?.shadow?.get(0)?.phases?.get(1)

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

class Belgardin(character: Character?) {
    val name = Raid.Name.BELGARDIN
    val isChecked = character?.checkList?.shadow?.get(1)?.isCheck ?: false
    private val isCompanionModeSaved = character?.checkList?.shadow?.get(1)?.isCompanionMode ?: true

    private val getOnePhase = character?.checkList?.shadow?.get(1)?.phases?.get(0)
    private val getTwoPhase = character?.checkList?.shadow?.get(1)?.phases?.get(1)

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
