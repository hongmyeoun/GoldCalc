package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase

import androidx.compose.runtime.Composable

@Composable
fun BasePhase(
    phase: Int,
    difficulty: String,
    clearCheck: Boolean,
    moreCheck: Boolean,
    isBoundSeeMore: Boolean = true,
    onLevelClicked: () -> Unit,
    onClearClicked: (Boolean) -> Unit,
    onMoreClicked: (Boolean) -> Unit,
    onBoundSeeMoreToggle: () -> Unit = {}
) {
    Level(
        phase = phase,
        difficulty = difficulty,
        clearCheck = clearCheck,
        moreCheck = moreCheck,
        onLevelClicked = onLevelClicked,
    )
    ClearMoreCheckBox(
        clearCheck = clearCheck,
        onClearClicked = { onClearClicked(it) },
        moreCheck = moreCheck,
        onMoreClicked = { onMoreClicked(it) },
        isBoundSeeMore = isBoundSeeMore,
        onBoundSeeMoreToggle = onBoundSeeMoreToggle
    )
}

@Composable
fun OnePhase(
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
    phaseOneBoundSeeMore: Boolean = true,
    onOnePhaseLevelClicked: () -> Unit,
    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
) {
    BossCard(
        rotaR = rotaR,
        raidBossImg = raidBossImg,
        tradeableTotal = tradeableTotal,
        boundTotal = boundTotal,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        phaseGoldTextUI = {
            OneGoldText(
                name = name,
                isCompanionMode = isCompanionMode,
                onCompanionModeClicked = onCompanionModeClicked,
                phaseOneTradeable = phaseOneTradeable,
                phaseOneBound = phaseOneBound
            )
        },
        phaseCheckUI = {
            BasePhase(
                phase = 1,
                difficulty = phaseOneLevel,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                isBoundSeeMore = phaseOneBoundSeeMore,
                onLevelClicked = { onOnePhaseLevelClicked() },
                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
            )
        }
    )
}

@Composable
fun TwoPhase(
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
    phaseOneBoundSeeMore: Boolean = true,
    onOnePhaseLevelClicked: () -> Unit,
    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},

    phaseTwoLevel: String,
    phaseTwoTradeable: Int,
    phaseTwoBound: Int,
    phaseTwoSMC: Boolean,
    phaseTwoCC: Boolean,
    phaseTwoBoundSeeMore: Boolean = true,
    onTwoPhaseLevelClicked: () -> Unit,
    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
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
            BasePhase(
                phase = 1,
                difficulty = phaseOneLevel,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                isBoundSeeMore = phaseOneBoundSeeMore,
                onLevelClicked = { onOnePhaseLevelClicked() },
                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
            )

            BasePhase(
                phase = 2,
                difficulty = phaseTwoLevel,
                clearCheck = phaseTwoCC,
                moreCheck = phaseTwoSMC,
                isBoundSeeMore = phaseTwoBoundSeeMore,
                onLevelClicked = { onTwoPhaseLevelClicked() },
                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
            )
        }
    )
}