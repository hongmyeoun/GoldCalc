package com.hongmyeoun.goldcalc.model.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hongmyeoun.goldcalc.model.constants.raid.Gold
import com.hongmyeoun.goldcalc.model.constants.raid.Raid

class PhaseInfo(
    private val raidName: String,
    initialCompanionMode: Boolean,
    private val phaseIndex: Int,
    difficulty: String,
    isClearCheck: Boolean,
    moreCheck: Boolean,
    isChecked: Boolean,
    boundSeeMore: Boolean = true,
) {
    var level by mutableStateOf(difficulty)
    var seeMoreCheck by mutableStateOf(moreCheck)
    var clearCheck by mutableStateOf(isClearCheck)
    var showCheck by mutableStateOf(isChecked)
    var isBoundSeeMore by mutableStateOf(boundSeeMore)
    var isCompanionMode by mutableStateOf(initialCompanionMode)

    var tradeableGold by mutableStateOf(0)
    var boundGold by mutableStateOf(0)
    var totalGold by mutableStateOf(0)

    init {
        recalculate()
    }

    fun recalculate() {
        val (t, b, tot) = GoldCalcFunction.calculateGold(
            raidName = raidName,
            isCompanionMode = isCompanionMode,
            phaseIndex = phaseIndex,
            level = level,
            clearCheck = clearCheck,
            moreCheck = seeMoreCheck,
            isBoundSeeMore = isBoundSeeMore
        )
        tradeableGold = t
        boundGold = b
        totalGold = tot
    }

    fun onLevelClicked() {
        level = GoldCalcFunction.levelDetector(level, isCompanionMode, raidName)
        recalculate()
    }

    fun onClearCheckBoxClicked(phaseChecked: Boolean) {
        clearCheck = phaseChecked
        recalculate()
    }

    fun onSeeMoreCheckBoxClicked(phaseChecked: Boolean) {
        seeMoreCheck = phaseChecked
        recalculate()
    }

    fun onBoundSeeMoreToggle() {
        isBoundSeeMore = !isBoundSeeMore
        recalculate()
    }

    fun onCompanionModeToggle() {
        isCompanionMode = !isCompanionMode
        if (isCompanionMode && level == Raid.Difficulty.KR_NIGHTMARE) {
            level = Raid.Difficulty.KR_MASTER
        } else if (!isCompanionMode && level == Raid.Difficulty.KR_NORMAL) {
            level = Raid.Difficulty.KR_HARD
        }
        recalculate()
    }

    fun onShowChecked() {
        showCheck = !showCheck
        if (!showCheck) {
            clearCheck = false
            seeMoreCheck = false
        }
        recalculate()
    }
}

object GoldCalcFunction {
    fun levelDetector(level: String, isCompanionMode: Boolean, raidName: String): String {
        return if (isCompanionMode) {
            when (level) {
                Raid.Difficulty.KR_NORMAL -> Raid.Difficulty.KR_HARD
                Raid.Difficulty.KR_HARD -> Raid.Difficulty.KR_MASTER
                else -> Raid.Difficulty.KR_NORMAL
            }
        } else {
            if (raidName == Raid.Name.CATHEDRAL) {
                if (level == Raid.Difficulty.KR_HARD) Raid.Difficulty.KR_MASTER
                else Raid.Difficulty.KR_HARD
            } else {
                when (level) {
                    Raid.Difficulty.KR_HARD -> Raid.Difficulty.KR_MASTER
                    Raid.Difficulty.KR_MASTER -> Raid.Difficulty.KR_NIGHTMARE
                    else -> Raid.Difficulty.KR_HARD
                }
            }
        }
    }

    fun calculateGold(
        raidName: String,
        isCompanionMode: Boolean,
        phaseIndex: Int,
        level: String,
        clearCheck: Boolean,
        moreCheck: Boolean,
        isBoundSeeMore: Boolean
    ): Triple<Int, Int, Int> {
        if (!clearCheck) return Triple(0, 0, 0)

        var tradeable = 0
        var bound = 0
        val seeMore: Int

        if (isCompanionMode) {
            val seeMoreList = when (raidName) {
                Raid.Name.CATHEDRAL -> Gold.Companion.Cathedral.seeMore[level]
                Raid.Name.SERCA -> Gold.Companion.Serca.seeMore[level]
                Raid.Name.BELGARDIN -> Gold.Companion.Belgardin.seeMore[level]
                Raid.Name.EVENT_RAID -> Gold.Companion.EventRaid.seeMore[level]
                else -> null
            } ?: listOf(0, 0)

            val clearList = when (raidName) {
                Raid.Name.CATHEDRAL -> Gold.Companion.Cathedral.clear[level]
                Raid.Name.SERCA -> Gold.Companion.Serca.clear[level]
                Raid.Name.BELGARDIN -> Gold.Companion.Belgardin.clear[level]
                Raid.Name.EVENT_RAID -> Gold.Companion.EventRaid.clear[level]
                else -> null
            } ?: listOf(0, 0)

            bound = clearList.getOrNull(phaseIndex) ?: 0
            seeMore = if (moreCheck) (seeMoreList.getOrNull(phaseIndex) ?: 0) else 0

            if (moreCheck) {
                if (isBoundSeeMore) {
                    if (bound >= seeMore) {
                        bound -= seeMore
                    } else {
                        val deficit = seeMore - bound
                        bound = 0
                        tradeable -= deficit
                    }
                } else {
                    tradeable -= seeMore
                }
            }
        } else {
            val seeMoreList = when (raidName) {
                Raid.Name.CATHEDRAL -> Gold.Party.Cathedral.seeMore[level]
                Raid.Name.SERCA -> Gold.Party.Serca.seeMore[level]
                Raid.Name.BELGARDIN -> Gold.Party.Belgardin.seeMore[level]
                Raid.Name.EVENT_RAID -> Gold.Party.EventRaid.seeMore[level]
                else -> null
            } ?: listOf(0, 0)

            val tradeableList = when (raidName) {
                Raid.Name.CATHEDRAL -> Gold.Party.Cathedral.clearTradeable[level]
                Raid.Name.SERCA -> Gold.Party.Serca.clearTradeable[level]
                Raid.Name.BELGARDIN -> Gold.Party.Belgardin.clearTradeable[level]
                Raid.Name.EVENT_RAID -> Gold.Party.EventRaid.clearTradeable[level]
                else -> null
            } ?: listOf(0, 0)

            val boundList = when (raidName) {
                Raid.Name.CATHEDRAL -> Gold.Party.Cathedral.clearBound[level]
                Raid.Name.SERCA -> Gold.Party.Serca.clearBound[level]
                Raid.Name.BELGARDIN -> Gold.Party.Belgardin.clearBound[level]
                Raid.Name.EVENT_RAID -> Gold.Party.EventRaid.clearBound[level]
                else -> null
            } ?: listOf(0, 0)

            tradeable = tradeableList.getOrNull(phaseIndex) ?: 0
            bound = boundList.getOrNull(phaseIndex) ?: 0
            seeMore = if (moreCheck) (seeMoreList.getOrNull(phaseIndex) ?: 0) else 0

            if (moreCheck) {
                if (isBoundSeeMore) {
                    if (bound >= seeMore) {
                        bound -= seeMore
                    } else {
                        val deficit = seeMore - bound
                        bound = 0
                        tradeable -= deficit
                    }
                } else {
                    tradeable -= seeMore
                }
            }
        }

        val total = tradeable + bound
        return Triple(tradeable, bound, total)
    }
}
