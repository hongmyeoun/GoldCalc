package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase

import androidx.compose.runtime.Composable
import com.hongmyeoun.goldcalc.model.constants.raid.Raid

@Composable
fun OneDifficultyPhase(
    phase: Int,
    difficulty: String,
    clearCheck: Boolean,
    moreCheck: Boolean,
    onClearClicked: (Boolean) -> Unit,
    onMoreClicked: (Boolean) -> Unit
) {
    Level(
        phase = phase,
        difficulty = difficulty,
        clearCheck = clearCheck,
        moreCheck = moreCheck,
        oneDifficult = true
    )
    ClearMoreCheckBox(
        clearCheck = clearCheck,
        onClearClicked = { onClearClicked(it) },
        moreCheck = moreCheck,
        onMoreClicked = { onMoreClicked(it) }
    )
}


@Composable
fun TwoPhaseNoHard(
    rotaR: Float,

    name: String,
    raidBossImg: Int,
    tradeableTotal: Int,
    boundTotal: Int,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},

    phaseOneTradeable: Int,
    phaseOneBound: Int,
    phaseOneSMC: Boolean,
    phaseOneCC: Boolean,
    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,

    phaseTwoTradeable: Int,
    phaseTwoBound: Int,
    phaseTwoSMC: Boolean,
    phaseTwoCC: Boolean,
    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
) {
    BossCard(
        rotaR = rotaR,
        raidBossImg = raidBossImg,
        tradeableTotal = tradeableTotal,
        boundTotal = boundTotal,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        phaseGoldTextUI = {
            TwoGoldText(
                name = name,
                isCompanionMode = isCompanionMode,
                onCompanionModeClicked = onCompanionModeClicked,
                phaseOneTradeable = phaseOneTradeable,
                phaseOneBound = phaseOneBound,
                phaseTwoTradeable = phaseTwoTradeable,
                phaseTwoBound = phaseTwoBound
            )
        },
        phaseCheckUI = {
            OneDifficultyPhase(
                phase = 1,
                difficulty = Raid.Difficulty.KR_NORMAL,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) }
            )

            OneDifficultyPhase(
                phase = 2,
                difficulty = Raid.Difficulty.KR_NORMAL,
                clearCheck = phaseTwoCC,
                moreCheck = phaseTwoSMC,
                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) }
            )
        }
    )
}

@Composable
fun FourPhaseLastHard(
    rotaR: Float,

    name: String,
    raidBossImg: Int,
    tradeableTotal: Int,
    boundTotal: Int,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},

    phaseOneLevel: String,
    phaseOneTradeable: Int,
    phaseOneBound: Int,
    phaseOneSMC: Boolean,
    phaseOneCC: Boolean,
    onOnePhaseLevelClicked: () -> Unit,
    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,

    phaseTwoLevel: String,
    phaseTwoTradeable: Int,
    phaseTwoBound: Int,
    phaseTwoSMC: Boolean,
    phaseTwoCC: Boolean,
    onTwoPhaseLevelClicked: () -> Unit,
    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,

    phaseThreeLevel: String,
    phaseThreeTradeable: Int,
    phaseThreeBound: Int,
    phaseThreeSMC: Boolean,
    phaseThreeCC: Boolean,
    onThreePhaseLevelClicked: () -> Unit,
    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,

    phaseFourTradeable: Int,
    phaseFourBound: Int,
    phaseFourSMC: Boolean,
    phaseFourCC: Boolean,
    onFourPhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onFourPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
) {
    BossCard(
        rotaR = rotaR,
        raidBossImg = raidBossImg,
        tradeableTotal = tradeableTotal,
        boundTotal = boundTotal,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        phaseGoldTextUI = {
            FourGoldText(
                name = name,
                isCompanionMode = isCompanionMode,
                onCompanionModeClicked = onCompanionModeClicked,
                phaseOneTradeable = phaseOneTradeable,
                phaseOneBound = phaseOneBound,
                phaseTwoTradeable = phaseTwoTradeable,
                phaseTwoBound = phaseTwoBound,
                phaseThreeTradeable = phaseThreeTradeable,
                phaseThreeBound = phaseThreeBound,
                phaseFourTradeable = phaseFourTradeable,
                phaseFourBound = phaseFourBound
            )
        },
        phaseCheckUI = {
            BasePhase(
                phase = 1,
                difficulty = phaseOneLevel,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                onLevelClicked = { onOnePhaseLevelClicked() },
                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) }
            )

            BasePhase(
                phase = 2,
                difficulty = phaseTwoLevel,
                clearCheck = phaseTwoCC,
                moreCheck = phaseTwoSMC,
                onLevelClicked = { onTwoPhaseLevelClicked() },
                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) }
            )

            BasePhase(
                phase = 3,
                difficulty = phaseThreeLevel,
                clearCheck = phaseThreeCC,
                moreCheck = phaseThreeSMC,
                onLevelClicked = { onThreePhaseLevelClicked() },
                onClearClicked = { onThreePhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onThreePhaseSeeMoreCheckBoxChecked(it) }
            )

            OneDifficultyPhase(
                phase = 4,
                difficulty = Raid.Difficulty.KR_HARD,
                clearCheck = phaseFourCC,
                moreCheck = phaseFourSMC,
                onClearClicked = { onFourPhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onFourPhaseSeeMoreCheckBoxChecked(it) }
            )
        }
    )
}
