package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase

import androidx.compose.runtime.Composable

@Composable
fun OnePhase(
    rotaR: Float,
    name: String,
    raidBossImg: Int,
    tradeableTotal: Int,
    boundTotal: Int,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},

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
        raidName = name,
        raidBossImg = raidBossImg,
        tradeableTotal = tradeableTotal,
        boundTotal = boundTotal,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        phaseGoldTextUI = { onInfoClicked ->
            OneGoldText(
                name = name,
                isCompanionMode = isCompanionMode,
                onCompanionModeClicked = onCompanionModeClicked,
                isGoldCheck = isGoldCheck,
                onGoldCheckChanged = onGoldCheckChanged,
                onInfoClicked = onInfoClicked
            )
        },
        phaseCheckUI = {
            CompactPhaseRow(
                phase = 1,
                difficulty = phaseOneLevel,
                tradeableGold = phaseOneTradeable,
                boundGold = phaseOneBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                isBoundSeeMore = phaseOneBoundSeeMore,
                onLevelClicked = onOnePhaseLevelClicked,
                onClearClicked = onOnePhaseClearCheckBoxChecked,
                onMoreClicked = onOnePhaseSeeMoreCheckBoxChecked,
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
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},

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
        raidName = name,
        raidBossImg = raidBossImg,
        tradeableTotal = tradeableTotal,
        boundTotal = boundTotal,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        phaseGoldTextUI = { onInfoClicked ->
            TwoGoldText(
                name = name,
                isCompanionMode = isCompanionMode,
                onCompanionModeClicked = onCompanionModeClicked,
                isGoldCheck = isGoldCheck,
                onGoldCheckChanged = onGoldCheckChanged,
                onInfoClicked = onInfoClicked
            )
        },
        phaseCheckUI = {
            CompactPhaseRow(
                phase = 1,
                difficulty = phaseOneLevel,
                tradeableGold = phaseOneTradeable,
                boundGold = phaseOneBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                isBoundSeeMore = phaseOneBoundSeeMore,
                onLevelClicked = onOnePhaseLevelClicked,
                onClearClicked = onOnePhaseClearCheckBoxChecked,
                onMoreClicked = onOnePhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
            )
            CompactPhaseRow(
                phase = 2,
                difficulty = phaseTwoLevel,
                tradeableGold = phaseTwoTradeable,
                boundGold = phaseTwoBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseTwoCC,
                moreCheck = phaseTwoSMC,
                isBoundSeeMore = phaseTwoBoundSeeMore,
                onLevelClicked = onTwoPhaseLevelClicked,
                onClearClicked = onTwoPhaseClearCheckBoxChecked,
                onMoreClicked = onTwoPhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
            )
        }
    )
}

@Composable
fun ThreePhase(
    rotaR: Float,
    name: String,
    raidBossImg: Int,
    tradeableTotal: Int,
    boundTotal: Int,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},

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

    phaseThreeLevel: String,
    phaseThreeTradeable: Int,
    phaseThreeBound: Int,
    phaseThreeSMC: Boolean,
    phaseThreeCC: Boolean,
    phaseThreeBoundSeeMore: Boolean = true,
    onThreePhaseLevelClicked: () -> Unit,
    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
) {
    BossCard(
        rotaR = rotaR,
        raidName = name,
        raidBossImg = raidBossImg,
        tradeableTotal = tradeableTotal,
        boundTotal = boundTotal,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        phaseGoldTextUI = { onInfoClicked ->
            ThreeGoldText(
                name = name,
                isCompanionMode = isCompanionMode,
                onCompanionModeClicked = onCompanionModeClicked,
                isGoldCheck = isGoldCheck,
                onGoldCheckChanged = onGoldCheckChanged,
                onInfoClicked = onInfoClicked
            )
        },
        phaseCheckUI = {
            CompactPhaseRow(
                phase = 1,
                difficulty = phaseOneLevel,
                tradeableGold = phaseOneTradeable,
                boundGold = phaseOneBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                isBoundSeeMore = phaseOneBoundSeeMore,
                onLevelClicked = onOnePhaseLevelClicked,
                onClearClicked = onOnePhaseClearCheckBoxChecked,
                onMoreClicked = onOnePhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
            )
            CompactPhaseRow(
                phase = 2,
                difficulty = phaseTwoLevel,
                tradeableGold = phaseTwoTradeable,
                boundGold = phaseTwoBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseTwoCC,
                moreCheck = phaseTwoSMC,
                isBoundSeeMore = phaseTwoBoundSeeMore,
                onLevelClicked = onTwoPhaseLevelClicked,
                onClearClicked = onTwoPhaseClearCheckBoxChecked,
                onMoreClicked = onTwoPhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
            )
            CompactPhaseRow(
                phase = 3,
                difficulty = phaseThreeLevel,
                tradeableGold = phaseThreeTradeable,
                boundGold = phaseThreeBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseThreeCC,
                moreCheck = phaseThreeSMC,
                isBoundSeeMore = phaseThreeBoundSeeMore,
                onLevelClicked = onThreePhaseLevelClicked,
                onClearClicked = onThreePhaseClearCheckBoxChecked,
                onMoreClicked = onThreePhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
            )
        }
    )
}

@Composable
fun FourPhase(
    rotaR: Float,
    name: String,
    raidBossImg: Int,
    tradeableTotal: Int,
    boundTotal: Int,
    isCompanionMode: Boolean = false,
    onCompanionModeClicked: () -> Unit = {},
    isGoldCheck: Boolean = false,
    onGoldCheckChanged: (Boolean) -> Unit = {},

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
    phaseThreeLevel: String,
    phaseThreeTradeable: Int,
    phaseThreeBound: Int,
    phaseThreeSMC: Boolean,
    phaseThreeCC: Boolean,
    phaseThreeBoundSeeMore: Boolean = true,
    onThreePhaseLevelClicked: () -> Unit,
    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
    phaseFourLevel: String,
    phaseFourTradeable: Int,
    phaseFourBound: Int,
    phaseFourSMC: Boolean,
    phaseFourCC: Boolean,
    phaseFourBoundSeeMore: Boolean = true,
    onFourPhaseLevelClicked: () -> Unit,
    onFourPhaseClearCheckBoxChecked: (Boolean) -> Unit,
    onFourPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
    onFourPhaseBoundSeeMoreToggle: () -> Unit = {},
) {
    BossCard(
        rotaR = rotaR,
        raidName = name,
        raidBossImg = raidBossImg,
        tradeableTotal = tradeableTotal,
        boundTotal = boundTotal,
        isCompanionMode = isCompanionMode,
        onCompanionModeClicked = onCompanionModeClicked,
        phaseGoldTextUI = { onInfoClicked ->
            FourGoldText(
                name = name,
                isCompanionMode = isCompanionMode,
                onCompanionModeClicked = onCompanionModeClicked,
                isGoldCheck = isGoldCheck,
                onGoldCheckChanged = onGoldCheckChanged,
                onInfoClicked = onInfoClicked
            )
        },
        phaseCheckUI = {
            CompactPhaseRow(
                phase = 1,
                difficulty = phaseOneLevel,
                tradeableGold = phaseOneTradeable,
                boundGold = phaseOneBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseOneCC,
                moreCheck = phaseOneSMC,
                isBoundSeeMore = phaseOneBoundSeeMore,
                onLevelClicked = onOnePhaseLevelClicked,
                onClearClicked = onOnePhaseClearCheckBoxChecked,
                onMoreClicked = onOnePhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
            )
            CompactPhaseRow(
                phase = 2,
                difficulty = phaseTwoLevel,
                tradeableGold = phaseTwoTradeable,
                boundGold = phaseTwoBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseTwoCC,
                moreCheck = phaseTwoSMC,
                isBoundSeeMore = phaseTwoBoundSeeMore,
                onLevelClicked = onTwoPhaseLevelClicked,
                onClearClicked = onTwoPhaseClearCheckBoxChecked,
                onMoreClicked = onTwoPhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
            )
            CompactPhaseRow(
                phase = 3,
                difficulty = phaseThreeLevel,
                tradeableGold = phaseThreeTradeable,
                boundGold = phaseThreeBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseThreeCC,
                moreCheck = phaseThreeSMC,
                isBoundSeeMore = phaseThreeBoundSeeMore,
                onLevelClicked = onThreePhaseLevelClicked,
                onClearClicked = onThreePhaseClearCheckBoxChecked,
                onMoreClicked = onThreePhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
            )
            CompactPhaseRow(
                phase = 4,
                difficulty = phaseFourLevel,
                tradeableGold = phaseFourTradeable,
                boundGold = phaseFourBound,
                isGoldCheck = isGoldCheck,
                clearCheck = phaseFourCC,
                moreCheck = phaseFourSMC,
                isBoundSeeMore = phaseFourBoundSeeMore,
                onLevelClicked = onFourPhaseLevelClicked,
                onClearClicked = onFourPhaseClearCheckBoxChecked,
                onMoreClicked = onFourPhaseSeeMoreCheckBoxChecked,
                onBoundSeeMoreToggle = onFourPhaseBoundSeeMoreToggle
            )
        }
    )
}

//package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase
//
//import androidx.compose.runtime.Composable
//
//@Composable
//fun BasePhase(
//    phase: Int,
//    difficulty: String,
//    clearCheck: Boolean,
//    moreCheck: Boolean,
//    isBoundSeeMore: Boolean = true,
//    onLevelClicked: () -> Unit,
//    onClearClicked: (Boolean) -> Unit,
//    onMoreClicked: (Boolean) -> Unit,
//    onBoundSeeMoreToggle: () -> Unit = {}
//) {
//    Level(
//        phase = phase,
//        difficulty = difficulty,
//        clearCheck = clearCheck,
//        moreCheck = moreCheck,
//        onLevelClicked = onLevelClicked,
//    )
//    ClearMoreCheckBox(
//        clearCheck = clearCheck,
//        onClearClicked = { onClearClicked(it) },
//        moreCheck = moreCheck,
//        onMoreClicked = { onMoreClicked(it) },
//        isBoundSeeMore = isBoundSeeMore,
//        onBoundSeeMoreToggle = onBoundSeeMoreToggle
//    )
//}
//
//@Composable
//fun OnePhase(
//    rotaR: Float,
//    name: String,
//    raidBossImg: Int,
//    tradeableTotal: Int,
//    boundTotal: Int,
//    isCompanionMode: Boolean = false,
//    onCompanionModeClicked: () -> Unit = {},
//    isGoldCheck: Boolean = false,
//    onGoldCheckChanged: (Boolean) -> Unit = {},
//
//    phaseOneLevel: String,
//    phaseOneTradeable: Int,
//    phaseOneBound: Int,
//    phaseOneSMC: Boolean,
//    phaseOneCC: Boolean,
//    phaseOneBoundSeeMore: Boolean = true,
//    onOnePhaseLevelClicked: () -> Unit,
//    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//) {
//    BossCard(
//        rotaR = rotaR,
//        raidName = name,
//        raidBossImg = raidBossImg,
//        tradeableTotal = tradeableTotal,
//        boundTotal = boundTotal,
//        isCompanionMode = isCompanionMode,
//        onCompanionModeClicked = onCompanionModeClicked,
//        phaseGoldTextUI = { onInfoClicked ->
//            OneGoldText(
//                name = name,
//                isCompanionMode = isCompanionMode,
//                onCompanionModeClicked = onCompanionModeClicked,
//                isGoldCheck = isGoldCheck,
//                onGoldCheckChanged = onGoldCheckChanged,
//                onInfoClicked = onInfoClicked,
//                phaseOneTradeable = phaseOneTradeable,
//                phaseOneBound = phaseOneBound
//            )
//        },
//        phaseCheckUI = {
//            BasePhase(
//                phase = 1,
//                difficulty = phaseOneLevel,
//                clearCheck = phaseOneCC,
//                moreCheck = phaseOneSMC,
//                isBoundSeeMore = phaseOneBoundSeeMore,
//                onLevelClicked = { onOnePhaseLevelClicked() },
//                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//            )
//        }
//    )
//}
//
//@Composable
//fun TwoPhase(
//    rotaR: Float,
//    name: String,
//    raidBossImg: Int,
//    tradeableTotal: Int,
//    boundTotal: Int,
//    isCompanionMode: Boolean = false,
//    onCompanionModeClicked: () -> Unit = {},
//    isGoldCheck: Boolean = false,
//    onGoldCheckChanged: (Boolean) -> Unit = {},
//
//    phaseOneLevel: String,
//    phaseOneTradeable: Int,
//    phaseOneBound: Int,
//    phaseOneSMC: Boolean,
//    phaseOneCC: Boolean,
//    phaseOneBoundSeeMore: Boolean = true,
//    onOnePhaseLevelClicked: () -> Unit,
//    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//
//    phaseTwoLevel: String,
//    phaseTwoTradeable: Int,
//    phaseTwoBound: Int,
//    phaseTwoSMC: Boolean,
//    phaseTwoCC: Boolean,
//    phaseTwoBoundSeeMore: Boolean = true,
//    onTwoPhaseLevelClicked: () -> Unit,
//    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
//) {
//    BossCard(
//        rotaR = rotaR,
//        raidName = name,
//        raidBossImg = raidBossImg,
//        tradeableTotal = tradeableTotal,
//        boundTotal = boundTotal,
//        isCompanionMode = isCompanionMode,
//        onCompanionModeClicked = onCompanionModeClicked,
//        phaseGoldTextUI = { onInfoClicked ->
//            TwoGoldText(
//                name = name,
//                isCompanionMode = isCompanionMode,
//                onCompanionModeClicked = onCompanionModeClicked,
//                isGoldCheck = isGoldCheck,
//                onGoldCheckChanged = onGoldCheckChanged,
//                onInfoClicked = onInfoClicked,
//                phaseOneTradeable = phaseOneTradeable,
//                phaseOneBound = phaseOneBound,
//                phaseTwoTradeable = phaseTwoTradeable,
//                phaseTwoBound = phaseTwoBound
//            )
//        },
//        phaseCheckUI = {
//            BasePhase(
//                phase = 1,
//                difficulty = phaseOneLevel,
//                clearCheck = phaseOneCC,
//                moreCheck = phaseOneSMC,
//                isBoundSeeMore = phaseOneBoundSeeMore,
//                onLevelClicked = { onOnePhaseLevelClicked() },
//                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//            )
//
//            BasePhase(
//                phase = 2,
//                difficulty = phaseTwoLevel,
//                clearCheck = phaseTwoCC,
//                moreCheck = phaseTwoSMC,
//                isBoundSeeMore = phaseTwoBoundSeeMore,
//                onLevelClicked = { onTwoPhaseLevelClicked() },
//                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
//            )
//        }
//    )
//}
//
//@Composable
//fun ThreePhase(
//    rotaR: Float,
//    name: String,
//    raidBossImg: Int,
//    tradeableTotal: Int,
//    boundTotal: Int,
//    isCompanionMode: Boolean = false,
//    onCompanionModeClicked: () -> Unit = {},
//    isGoldCheck: Boolean = false,
//    onGoldCheckChanged: (Boolean) -> Unit = {},
//
//    phaseOneLevel: String,
//    phaseOneTradeable: Int,
//    phaseOneBound: Int,
//    phaseOneSMC: Boolean,
//    phaseOneCC: Boolean,
//    phaseOneBoundSeeMore: Boolean = true,
//    onOnePhaseLevelClicked: () -> Unit,
//    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//
//    phaseTwoLevel: String,
//    phaseTwoTradeable: Int,
//    phaseTwoBound: Int,
//    phaseTwoSMC: Boolean,
//    phaseTwoCC: Boolean,
//    phaseTwoBoundSeeMore: Boolean = true,
//    onTwoPhaseLevelClicked: () -> Unit,
//    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
//
//    phaseThreeLevel: String,
//    phaseThreeTradeable: Int,
//    phaseThreeBound: Int,
//    phaseThreeSMC: Boolean,
//    phaseThreeCC: Boolean,
//    phaseThreeBoundSeeMore: Boolean = true,
//    onThreePhaseLevelClicked: () -> Unit,
//    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
//) {
//    BossCard(
//        rotaR = rotaR,
//        raidName = name,
//        raidBossImg = raidBossImg,
//        tradeableTotal = tradeableTotal,
//        boundTotal = boundTotal,
//        isCompanionMode = isCompanionMode,
//        onCompanionModeClicked = onCompanionModeClicked,
//        phaseGoldTextUI = { onInfoClicked ->
//            ThreeGoldText(
//                name = name,
//                isCompanionMode = isCompanionMode,
//                onCompanionModeClicked = onCompanionModeClicked,
//                isGoldCheck = isGoldCheck,
//                onGoldCheckChanged = onGoldCheckChanged,
//                onInfoClicked = onInfoClicked,
//                phaseOneTradeable = phaseOneTradeable,
//                phaseOneBound = phaseOneBound,
//                phaseTwoTradeable = phaseTwoTradeable,
//                phaseTwoBound = phaseTwoBound,
//                phaseThreeTradeable = phaseThreeTradeable,
//                phaseThreeBound = phaseThreeBound
//            )
//        },
//        phaseCheckUI = {
//            BasePhase(
//                phase = 1,
//                difficulty = phaseOneLevel,
//                clearCheck = phaseOneCC,
//                moreCheck = phaseOneSMC,
//                isBoundSeeMore = phaseOneBoundSeeMore,
//                onLevelClicked = { onOnePhaseLevelClicked() },
//                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//            )
//
//            BasePhase(
//                phase = 2,
//                difficulty = phaseTwoLevel,
//                clearCheck = phaseTwoCC,
//                moreCheck = phaseTwoSMC,
//                isBoundSeeMore = phaseTwoBoundSeeMore,
//                onLevelClicked = { onTwoPhaseLevelClicked() },
//                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
//            )
//
//            BasePhase(
//                phase = 3,
//                difficulty = phaseThreeLevel,
//                clearCheck = phaseThreeCC,
//                moreCheck = phaseThreeSMC,
//                isBoundSeeMore = phaseThreeBoundSeeMore,
//                onLevelClicked = { onThreePhaseLevelClicked() },
//                onClearClicked = { onThreePhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onThreePhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
//            )
//        }
//    )
//}
//
//@Composable
//fun FourPhase(
//    rotaR: Float,
//    name: String,
//    raidBossImg: Int,
//    tradeableTotal: Int,
//    boundTotal: Int,
//    isCompanionMode: Boolean = false,
//    onCompanionModeClicked: () -> Unit = {},
//    isGoldCheck: Boolean = false,
//    onGoldCheckChanged: (Boolean) -> Unit = {},
//    phaseOneLevel: String,
//    phaseOneTradeable: Int,
//    phaseOneBound: Int,
//    phaseOneSMC: Boolean,
//    phaseOneCC: Boolean,
//    phaseOneBoundSeeMore: Boolean = true,
//    onOnePhaseLevelClicked: () -> Unit,
//    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//    phaseTwoLevel: String,
//    phaseTwoTradeable: Int,
//    phaseTwoBound: Int,
//    phaseTwoSMC: Boolean,
//    phaseTwoCC: Boolean,
//    phaseTwoBoundSeeMore: Boolean = true,
//    onTwoPhaseLevelClicked: () -> Unit,
//    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
//    phaseThreeLevel: String,
//    phaseThreeTradeable: Int,
//    phaseThreeBound: Int,
//    phaseThreeSMC: Boolean,
//    phaseThreeCC: Boolean,
//    phaseThreeBoundSeeMore: Boolean = true,
//    onThreePhaseLevelClicked: () -> Unit,
//    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
//    phaseFourLevel: String,
//    phaseFourTradeable: Int,
//    phaseFourBound: Int,
//    phaseFourSMC: Boolean,
//    phaseFourCC: Boolean,
//    phaseFourBoundSeeMore: Boolean = true,
//    onFourPhaseLevelClicked: () -> Unit,
//    onFourPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//    onFourPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//    onFourPhaseBoundSeeMoreToggle: () -> Unit = {},
//) {
//    BossCard(
//        rotaR = rotaR,
//        raidName = name,
//        raidBossImg = raidBossImg,
//        tradeableTotal = tradeableTotal,
//        boundTotal = boundTotal,
//        isCompanionMode = isCompanionMode,
//        onCompanionModeClicked = onCompanionModeClicked,
//        phaseGoldTextUI = { onInfoClicked ->
//            FourGoldText(
//                name = name,
//                isCompanionMode = isCompanionMode,
//                onCompanionModeClicked = onCompanionModeClicked,
//                isGoldCheck = isGoldCheck,
//                onGoldCheckChanged = onGoldCheckChanged,
//                onInfoClicked = onInfoClicked,
//                phaseOneTradeable = phaseOneTradeable,
//                phaseOneBound = phaseOneBound,
//                phaseTwoTradeable = phaseTwoTradeable,
//                phaseTwoBound = phaseTwoBound,
//                phaseThreeTradeable = phaseThreeTradeable,
//                phaseThreeBound = phaseThreeBound,
//                phaseFourTradeable = phaseFourTradeable,
//                phaseFourBound = phaseFourBound
//            )
//        },
//        phaseCheckUI = {
//            BasePhase(
//                phase = 1,
//                difficulty = phaseOneLevel,
//                clearCheck = phaseOneCC,
//                moreCheck = phaseOneSMC,
//                isBoundSeeMore = phaseOneBoundSeeMore,
//                onLevelClicked = { onOnePhaseLevelClicked() },
//                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//            )
//            BasePhase(
//                phase = 2,
//                difficulty = phaseTwoLevel,
//                clearCheck = phaseTwoCC,
//                moreCheck = phaseTwoSMC,
//                isBoundSeeMore = phaseTwoBoundSeeMore,
//                onLevelClicked = { onTwoPhaseLevelClicked() },
//                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
//            )
//            BasePhase(
//                phase = 3,
//                difficulty = phaseThreeLevel,
//                clearCheck = phaseThreeCC,
//                moreCheck = phaseThreeSMC,
//                isBoundSeeMore = phaseThreeBoundSeeMore,
//                onLevelClicked = { onThreePhaseLevelClicked() },
//                onClearClicked = { onThreePhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onThreePhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
//            )
//            BasePhase(
//                phase = 4,
//                difficulty = phaseFourLevel,
//                clearCheck = phaseFourCC,
//                moreCheck = phaseFourSMC,
//                isBoundSeeMore = phaseFourBoundSeeMore,
//                onLevelClicked = { onFourPhaseLevelClicked() },
//                onClearClicked = { onFourPhaseClearCheckBoxChecked(it) },
//                onMoreClicked = { onFourPhaseSeeMoreCheckBoxChecked(it) },
//                onBoundSeeMoreToggle = onFourPhaseBoundSeeMoreToggle
//            )
//        }
//    )
//}
//
////package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase
////
////import androidx.compose.runtime.Composable
////
////@Composable
////fun BasePhase(
////    phase: Int,
////    difficulty: String,
////    clearCheck: Boolean,
////    moreCheck: Boolean,
////    isBoundSeeMore: Boolean = true,
////    onLevelClicked: () -> Unit,
////    onClearClicked: (Boolean) -> Unit,
////    onMoreClicked: (Boolean) -> Unit,
////    onBoundSeeMoreToggle: () -> Unit = {}
////) {
////    Level(
////        phase = phase,
////        difficulty = difficulty,
////        clearCheck = clearCheck,
////        moreCheck = moreCheck,
////        onLevelClicked = onLevelClicked,
////    )
////    ClearMoreCheckBox(
////        clearCheck = clearCheck,
////        onClearClicked = { onClearClicked(it) },
////        moreCheck = moreCheck,
////        onMoreClicked = { onMoreClicked(it) },
////        isBoundSeeMore = isBoundSeeMore,
////        onBoundSeeMoreToggle = onBoundSeeMoreToggle
////    )
////}
////
////@Composable
////fun OnePhase(
////    rotaR: Float,
////    name: String,
////    raidBossImg: Int,
////    tradeableTotal: Int,
////    boundTotal: Int,
////    isCompanionMode: Boolean = false,
////    onCompanionModeClicked: () -> Unit = {},
////    isGoldCheck: Boolean = false,
////    onGoldCheckChanged: (Boolean) -> Unit = {},
////
////    phaseOneLevel: String,
////    phaseOneTradeable: Int,
////    phaseOneBound: Int,
////    phaseOneSMC: Boolean,
////    phaseOneCC: Boolean,
////    phaseOneBoundSeeMore: Boolean = true,
////    onOnePhaseLevelClicked: () -> Unit,
////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
////) {
////    BossCard(
////        rotaR = rotaR,
////        raidName = name,
////        raidBossImg = raidBossImg,
////        tradeableTotal = tradeableTotal,
////        boundTotal = boundTotal,
////        isCompanionMode = isCompanionMode,
////        onCompanionModeClicked = onCompanionModeClicked,
////        phaseGoldTextUI = {
////            OneGoldText(
////                name = name,
////                isCompanionMode = isCompanionMode,
////                onCompanionModeClicked = onCompanionModeClicked,
////                isGoldCheck = isGoldCheck,
////                onGoldCheckChanged = onGoldCheckChanged,
////                phaseOneTradeable = phaseOneTradeable,
////                phaseOneBound = phaseOneBound
////            )
////        },
////        phaseCheckUI = {
////            BasePhase(
////                phase = 1,
////                difficulty = phaseOneLevel,
////                clearCheck = phaseOneCC,
////                moreCheck = phaseOneSMC,
////                isBoundSeeMore = phaseOneBoundSeeMore,
////                onLevelClicked = { onOnePhaseLevelClicked() },
////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
////            )
////        }
////    )
////}
////
////@Composable
////fun TwoPhase(
////    rotaR: Float,
////    name: String,
////    raidBossImg: Int,
////    tradeableTotal: Int,
////    boundTotal: Int,
////    isCompanionMode: Boolean = false,
////    onCompanionModeClicked: () -> Unit = {},
////    isGoldCheck: Boolean = false,
////    onGoldCheckChanged: (Boolean) -> Unit = {},
////
////    phaseOneLevel: String,
////    phaseOneTradeable: Int,
////    phaseOneBound: Int,
////    phaseOneSMC: Boolean,
////    phaseOneCC: Boolean,
////    phaseOneBoundSeeMore: Boolean = true,
////    onOnePhaseLevelClicked: () -> Unit,
////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
////
////    phaseTwoLevel: String,
////    phaseTwoTradeable: Int,
////    phaseTwoBound: Int,
////    phaseTwoSMC: Boolean,
////    phaseTwoCC: Boolean,
////    phaseTwoBoundSeeMore: Boolean = true,
////    onTwoPhaseLevelClicked: () -> Unit,
////    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
////) {
////    BossCard(
////        rotaR = rotaR,
////        raidName = name,
////        raidBossImg = raidBossImg,
////        tradeableTotal = tradeableTotal,
////        boundTotal = boundTotal,
////        isCompanionMode = isCompanionMode,
////        onCompanionModeClicked = onCompanionModeClicked,
////        phaseGoldTextUI = {
////            TwoGoldText(
////                name = name,
////                isCompanionMode = isCompanionMode,
////                onCompanionModeClicked = onCompanionModeClicked,
////                isGoldCheck = isGoldCheck,
////                onGoldCheckChanged = onGoldCheckChanged,
////                phaseOneTradeable = phaseOneTradeable,
////                phaseOneBound = phaseOneBound,
////                phaseTwoTradeable = phaseTwoTradeable,
////                phaseTwoBound = phaseTwoBound
////            )
////        },
////        phaseCheckUI = {
////            BasePhase(
////                phase = 1,
////                difficulty = phaseOneLevel,
////                clearCheck = phaseOneCC,
////                moreCheck = phaseOneSMC,
////                isBoundSeeMore = phaseOneBoundSeeMore,
////                onLevelClicked = { onOnePhaseLevelClicked() },
////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
////            )
////
////            BasePhase(
////                phase = 2,
////                difficulty = phaseTwoLevel,
////                clearCheck = phaseTwoCC,
////                moreCheck = phaseTwoSMC,
////                isBoundSeeMore = phaseTwoBoundSeeMore,
////                onLevelClicked = { onTwoPhaseLevelClicked() },
////                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
////            )
////        }
////    )
////}
////
////@Composable
////fun ThreePhase(
////    rotaR: Float,
////    name: String,
////    raidBossImg: Int,
////    tradeableTotal: Int,
////    boundTotal: Int,
////    isCompanionMode: Boolean = false,
////    onCompanionModeClicked: () -> Unit = {},
////    isGoldCheck: Boolean = false,
////    onGoldCheckChanged: (Boolean) -> Unit = {},
////
////    phaseOneLevel: String,
////    phaseOneTradeable: Int,
////    phaseOneBound: Int,
////    phaseOneSMC: Boolean,
////    phaseOneCC: Boolean,
////    phaseOneBoundSeeMore: Boolean = true,
////    onOnePhaseLevelClicked: () -> Unit,
////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
////
////    phaseTwoLevel: String,
////    phaseTwoTradeable: Int,
////    phaseTwoBound: Int,
////    phaseTwoSMC: Boolean,
////    phaseTwoCC: Boolean,
////    phaseTwoBoundSeeMore: Boolean = true,
////    onTwoPhaseLevelClicked: () -> Unit,
////    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
////
////    phaseThreeLevel: String,
////    phaseThreeTradeable: Int,
////    phaseThreeBound: Int,
////    phaseThreeSMC: Boolean,
////    phaseThreeCC: Boolean,
////    phaseThreeBoundSeeMore: Boolean = true,
////    onThreePhaseLevelClicked: () -> Unit,
////    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
////) {
////    BossCard(
////        rotaR = rotaR,
////        raidName = name,
////        raidBossImg = raidBossImg,
////        tradeableTotal = tradeableTotal,
////        boundTotal = boundTotal,
////        isCompanionMode = isCompanionMode,
////        onCompanionModeClicked = onCompanionModeClicked,
////        phaseGoldTextUI = {
////            ThreeGoldText(
////                name = name,
////                isCompanionMode = isCompanionMode,
////                onCompanionModeClicked = onCompanionModeClicked,
////                isGoldCheck = isGoldCheck,
////                onGoldCheckChanged = onGoldCheckChanged,
////                phaseOneTradeable = phaseOneTradeable,
////                phaseOneBound = phaseOneBound,
////                phaseTwoTradeable = phaseTwoTradeable,
////                phaseTwoBound = phaseTwoBound,
////                phaseThreeTradeable = phaseThreeTradeable,
////                phaseThreeBound = phaseThreeBound
////            )
////        },
////        phaseCheckUI = {
////            BasePhase(
////                phase = 1,
////                difficulty = phaseOneLevel,
////                clearCheck = phaseOneCC,
////                moreCheck = phaseOneSMC,
////                isBoundSeeMore = phaseOneBoundSeeMore,
////                onLevelClicked = { onOnePhaseLevelClicked() },
////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
////            )
////
////            BasePhase(
////                phase = 2,
////                difficulty = phaseTwoLevel,
////                clearCheck = phaseTwoCC,
////                moreCheck = phaseTwoSMC,
////                isBoundSeeMore = phaseTwoBoundSeeMore,
////                onLevelClicked = { onTwoPhaseLevelClicked() },
////                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
////            )
////
////            BasePhase(
////                phase = 3,
////                difficulty = phaseThreeLevel,
////                clearCheck = phaseThreeCC,
////                moreCheck = phaseThreeSMC,
////                isBoundSeeMore = phaseThreeBoundSeeMore,
////                onLevelClicked = { onThreePhaseLevelClicked() },
////                onClearClicked = { onThreePhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onThreePhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
////            )
////        }
////    )
////}
////
////@Composable
////fun FourPhase(
////    rotaR: Float,
////    name: String,
////    raidBossImg: Int,
////    tradeableTotal: Int,
////    boundTotal: Int,
////    isCompanionMode: Boolean = false,
////    onCompanionModeClicked: () -> Unit = {},
////    isGoldCheck: Boolean = false,
////    onGoldCheckChanged: (Boolean) -> Unit = {},
////    phaseOneLevel: String,
////    phaseOneTradeable: Int,
////    phaseOneBound: Int,
////    phaseOneSMC: Boolean,
////    phaseOneCC: Boolean,
////    phaseOneBoundSeeMore: Boolean = true,
////    onOnePhaseLevelClicked: () -> Unit,
////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
////    phaseTwoLevel: String,
////    phaseTwoTradeable: Int,
////    phaseTwoBound: Int,
////    phaseTwoSMC: Boolean,
////    phaseTwoCC: Boolean,
////    phaseTwoBoundSeeMore: Boolean = true,
////    onTwoPhaseLevelClicked: () -> Unit,
////    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
////    phaseThreeLevel: String,
////    phaseThreeTradeable: Int,
////    phaseThreeBound: Int,
////    phaseThreeSMC: Boolean,
////    phaseThreeCC: Boolean,
////    phaseThreeBoundSeeMore: Boolean = true,
////    onThreePhaseLevelClicked: () -> Unit,
////    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
////    phaseFourLevel: String,
////    phaseFourTradeable: Int,
////    phaseFourBound: Int,
////    phaseFourSMC: Boolean,
////    phaseFourCC: Boolean,
////    phaseFourBoundSeeMore: Boolean = true,
////    onFourPhaseLevelClicked: () -> Unit,
////    onFourPhaseClearCheckBoxChecked: (Boolean) -> Unit,
////    onFourPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
////    onFourPhaseBoundSeeMoreToggle: () -> Unit = {},
////) {
////    BossCard(
////        rotaR = rotaR,
////        raidName = name,
////        raidBossImg = raidBossImg,
////        tradeableTotal = tradeableTotal,
////        boundTotal = boundTotal,
////        isCompanionMode = isCompanionMode,
////        onCompanionModeClicked = onCompanionModeClicked,
////        phaseGoldTextUI = {
////            FourGoldText(
////                name = name,
////                isCompanionMode = isCompanionMode,
////                onCompanionModeClicked = onCompanionModeClicked,
////                isGoldCheck = isGoldCheck,
////                onGoldCheckChanged = onGoldCheckChanged,
////                phaseOneTradeable = phaseOneTradeable,
////                phaseOneBound = phaseOneBound,
////                phaseTwoTradeable = phaseTwoTradeable,
////                phaseTwoBound = phaseTwoBound,
////                phaseThreeTradeable = phaseThreeTradeable,
////                phaseThreeBound = phaseThreeBound,
////                phaseFourTradeable = phaseFourTradeable,
////                phaseFourBound = phaseFourBound
////            )
////        },
////        phaseCheckUI = {
////            BasePhase(
////                phase = 1,
////                difficulty = phaseOneLevel,
////                clearCheck = phaseOneCC,
////                moreCheck = phaseOneSMC,
////                isBoundSeeMore = phaseOneBoundSeeMore,
////                onLevelClicked = { onOnePhaseLevelClicked() },
////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
////            )
////            BasePhase(
////                phase = 2,
////                difficulty = phaseTwoLevel,
////                clearCheck = phaseTwoCC,
////                moreCheck = phaseTwoSMC,
////                isBoundSeeMore = phaseTwoBoundSeeMore,
////                onLevelClicked = { onTwoPhaseLevelClicked() },
////                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
////            )
////            BasePhase(
////                phase = 3,
////                difficulty = phaseThreeLevel,
////                clearCheck = phaseThreeCC,
////                moreCheck = phaseThreeSMC,
////                isBoundSeeMore = phaseThreeBoundSeeMore,
////                onLevelClicked = { onThreePhaseLevelClicked() },
////                onClearClicked = { onThreePhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onThreePhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
////            )
////            BasePhase(
////                phase = 4,
////                difficulty = phaseFourLevel,
////                clearCheck = phaseFourCC,
////                moreCheck = phaseFourSMC,
////                isBoundSeeMore = phaseFourBoundSeeMore,
////                onLevelClicked = { onFourPhaseLevelClicked() },
////                onClearClicked = { onFourPhaseClearCheckBoxChecked(it) },
////                onMoreClicked = { onFourPhaseSeeMoreCheckBoxChecked(it) },
////                onBoundSeeMoreToggle = onFourPhaseBoundSeeMoreToggle
////            )
////        }
////    )
////}
////
////
//////package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase
//////
//////import androidx.compose.runtime.Composable
//////
//////@Composable
//////fun BasePhase(
//////    phase: Int,
//////    difficulty: String,
//////    clearCheck: Boolean,
//////    moreCheck: Boolean,
//////    isBoundSeeMore: Boolean = true,
//////    onLevelClicked: () -> Unit,
//////    onClearClicked: (Boolean) -> Unit,
//////    onMoreClicked: (Boolean) -> Unit,
//////    onBoundSeeMoreToggle: () -> Unit = {}
//////) {
//////    Level(
//////        phase = phase,
//////        difficulty = difficulty,
//////        clearCheck = clearCheck,
//////        moreCheck = moreCheck,
//////        onLevelClicked = onLevelClicked,
//////    )
//////    ClearMoreCheckBox(
//////        clearCheck = clearCheck,
//////        onClearClicked = { onClearClicked(it) },
//////        moreCheck = moreCheck,
//////        onMoreClicked = { onMoreClicked(it) },
//////        isBoundSeeMore = isBoundSeeMore,
//////        onBoundSeeMoreToggle = onBoundSeeMoreToggle
//////    )
//////}
//////
//////@Composable
//////fun OnePhase(
//////    rotaR: Float,
//////    name: String,
//////    raidBossImg: Int,
//////    tradeableTotal: Int,
//////    boundTotal: Int,
//////    isCompanionMode: Boolean = false,
//////    onCompanionModeClicked: () -> Unit = {},
//////    isGoldCheck: Boolean = false,
//////    onGoldCheckChanged: (Boolean) -> Unit = {},
//////
//////    phaseOneLevel: String,
//////    phaseOneTradeable: Int,
//////    phaseOneBound: Int,
//////    phaseOneSMC: Boolean,
//////    phaseOneCC: Boolean,
//////    phaseOneBoundSeeMore: Boolean = true,
//////    onOnePhaseLevelClicked: () -> Unit,
//////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//////) {
//////    BossCard(
//////        rotaR = rotaR,
//////        raidBossImg = raidBossImg,
//////        tradeableTotal = tradeableTotal,
//////        boundTotal = boundTotal,
//////        isCompanionMode = isCompanionMode,
//////        onCompanionModeClicked = onCompanionModeClicked,
//////        phaseGoldTextUI = {
//////            OneGoldText(
//////                name = name,
//////                isCompanionMode = isCompanionMode,
//////                onCompanionModeClicked = onCompanionModeClicked,
//////                isGoldCheck = isGoldCheck,
//////                onGoldCheckChanged = onGoldCheckChanged,
//////                phaseOneTradeable = phaseOneTradeable,
//////                phaseOneBound = phaseOneBound
//////            )
//////        },
//////        phaseCheckUI = {
//////            BasePhase(
//////                phase = 1,
//////                difficulty = phaseOneLevel,
//////                clearCheck = phaseOneCC,
//////                moreCheck = phaseOneSMC,
//////                isBoundSeeMore = phaseOneBoundSeeMore,
//////                onLevelClicked = { onOnePhaseLevelClicked() },
//////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//////            )
//////        }
//////    )
//////}
//////
//////@Composable
//////fun TwoPhase(
//////    rotaR: Float,
//////    name: String,
//////    raidBossImg: Int,
//////    tradeableTotal: Int,
//////    boundTotal: Int,
//////    isCompanionMode: Boolean = false,
//////    onCompanionModeClicked: () -> Unit = {},
//////    isGoldCheck: Boolean = false,
//////    onGoldCheckChanged: (Boolean) -> Unit = {},
//////
//////    phaseOneLevel: String,
//////    phaseOneTradeable: Int,
//////    phaseOneBound: Int,
//////    phaseOneSMC: Boolean,
//////    phaseOneCC: Boolean,
//////    phaseOneBoundSeeMore: Boolean = true,
//////    onOnePhaseLevelClicked: () -> Unit,
//////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//////
//////    phaseTwoLevel: String,
//////    phaseTwoTradeable: Int,
//////    phaseTwoBound: Int,
//////    phaseTwoSMC: Boolean,
//////    phaseTwoCC: Boolean,
//////    phaseTwoBoundSeeMore: Boolean = true,
//////    onTwoPhaseLevelClicked: () -> Unit,
//////    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
//////) {
//////    BossCard(
//////        rotaR = rotaR,
//////        raidBossImg = raidBossImg,
//////        tradeableTotal = tradeableTotal,
//////        boundTotal = boundTotal,
//////        isCompanionMode = isCompanionMode,
//////        onCompanionModeClicked = onCompanionModeClicked,
//////        phaseGoldTextUI = {
//////            TwoGoldText(
//////                name = name,
//////                isCompanionMode = isCompanionMode,
//////                onCompanionModeClicked = onCompanionModeClicked,
//////                isGoldCheck = isGoldCheck,
//////                onGoldCheckChanged = onGoldCheckChanged,
//////                phaseOneTradeable = phaseOneTradeable,
//////                phaseOneBound = phaseOneBound,
//////                phaseTwoTradeable = phaseTwoTradeable,
//////                phaseTwoBound = phaseTwoBound
//////            )
//////        },
//////        phaseCheckUI = {
//////            BasePhase(
//////                phase = 1,
//////                difficulty = phaseOneLevel,
//////                clearCheck = phaseOneCC,
//////                moreCheck = phaseOneSMC,
//////                isBoundSeeMore = phaseOneBoundSeeMore,
//////                onLevelClicked = { onOnePhaseLevelClicked() },
//////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//////            )
//////
//////            BasePhase(
//////                phase = 2,
//////                difficulty = phaseTwoLevel,
//////                clearCheck = phaseTwoCC,
//////                moreCheck = phaseTwoSMC,
//////                isBoundSeeMore = phaseTwoBoundSeeMore,
//////                onLevelClicked = { onTwoPhaseLevelClicked() },
//////                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
//////            )
//////        }
//////    )
//////}
//////
//////@Composable
//////fun ThreePhase(
//////    rotaR: Float,
//////    name: String,
//////    raidBossImg: Int,
//////    tradeableTotal: Int,
//////    boundTotal: Int,
//////    isCompanionMode: Boolean = false,
//////    onCompanionModeClicked: () -> Unit = {},
//////    isGoldCheck: Boolean = false,
//////    onGoldCheckChanged: (Boolean) -> Unit = {},
//////
//////    phaseOneLevel: String,
//////    phaseOneTradeable: Int,
//////    phaseOneBound: Int,
//////    phaseOneSMC: Boolean,
//////    phaseOneCC: Boolean,
//////    phaseOneBoundSeeMore: Boolean = true,
//////    onOnePhaseLevelClicked: () -> Unit,
//////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//////
//////    phaseTwoLevel: String,
//////    phaseTwoTradeable: Int,
//////    phaseTwoBound: Int,
//////    phaseTwoSMC: Boolean,
//////    phaseTwoCC: Boolean,
//////    phaseTwoBoundSeeMore: Boolean = true,
//////    onTwoPhaseLevelClicked: () -> Unit,
//////    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
//////
//////    phaseThreeLevel: String,
//////    phaseThreeTradeable: Int,
//////    phaseThreeBound: Int,
//////    phaseThreeSMC: Boolean,
//////    phaseThreeCC: Boolean,
//////    phaseThreeBoundSeeMore: Boolean = true,
//////    onThreePhaseLevelClicked: () -> Unit,
//////    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
//////) {
//////    BossCard(
//////        rotaR = rotaR,
//////        raidBossImg = raidBossImg,
//////        tradeableTotal = tradeableTotal,
//////        boundTotal = boundTotal,
//////        isCompanionMode = isCompanionMode,
//////        onCompanionModeClicked = onCompanionModeClicked,
//////        phaseGoldTextUI = {
//////            ThreeGoldText(
//////                name = name,
//////                isCompanionMode = isCompanionMode,
//////                onCompanionModeClicked = onCompanionModeClicked,
//////                isGoldCheck = isGoldCheck,
//////                onGoldCheckChanged = onGoldCheckChanged,
//////                phaseOneTradeable = phaseOneTradeable,
//////                phaseOneBound = phaseOneBound,
//////                phaseTwoTradeable = phaseTwoTradeable,
//////                phaseTwoBound = phaseTwoBound,
//////                phaseThreeTradeable = phaseThreeTradeable,
//////                phaseThreeBound = phaseThreeBound
//////            )
//////        },
//////        phaseCheckUI = {
//////            BasePhase(
//////                phase = 1,
//////                difficulty = phaseOneLevel,
//////                clearCheck = phaseOneCC,
//////                moreCheck = phaseOneSMC,
//////                isBoundSeeMore = phaseOneBoundSeeMore,
//////                onLevelClicked = { onOnePhaseLevelClicked() },
//////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//////            )
//////
//////            BasePhase(
//////                phase = 2,
//////                difficulty = phaseTwoLevel,
//////                clearCheck = phaseTwoCC,
//////                moreCheck = phaseTwoSMC,
//////                isBoundSeeMore = phaseTwoBoundSeeMore,
//////                onLevelClicked = { onTwoPhaseLevelClicked() },
//////                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
//////            )
//////
//////            BasePhase(
//////                phase = 3,
//////                difficulty = phaseThreeLevel,
//////                clearCheck = phaseThreeCC,
//////                moreCheck = phaseThreeSMC,
//////                isBoundSeeMore = phaseThreeBoundSeeMore,
//////                onLevelClicked = { onThreePhaseLevelClicked() },
//////                onClearClicked = { onThreePhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onThreePhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
//////            )
//////        }
//////    )
//////}
//////
//////@Composable
//////fun FourPhase(
//////    rotaR: Float,
//////    name: String,
//////    raidBossImg: Int,
//////    tradeableTotal: Int,
//////    boundTotal: Int,
//////    isCompanionMode: Boolean = false,
//////    onCompanionModeClicked: () -> Unit = {},
//////    isGoldCheck: Boolean = false,
//////    onGoldCheckChanged: (Boolean) -> Unit = {},
//////
//////    phaseOneLevel: String,
//////    phaseOneTradeable: Int,
//////    phaseOneBound: Int,
//////    phaseOneSMC: Boolean,
//////    phaseOneCC: Boolean,
//////    phaseOneBoundSeeMore: Boolean = true,
//////    onOnePhaseLevelClicked: () -> Unit,
//////    onOnePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onOnePhaseBoundSeeMoreToggle: () -> Unit = {},
//////
//////    phaseTwoLevel: String,
//////    phaseTwoTradeable: Int,
//////    phaseTwoBound: Int,
//////    phaseTwoSMC: Boolean,
//////    phaseTwoCC: Boolean,
//////    phaseTwoBoundSeeMore: Boolean = true,
//////    onTwoPhaseLevelClicked: () -> Unit,
//////    onTwoPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onTwoPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onTwoPhaseBoundSeeMoreToggle: () -> Unit = {},
//////
//////    phaseThreeLevel: String,
//////    phaseThreeTradeable: Int,
//////    phaseThreeBound: Int,
//////    phaseThreeSMC: Boolean,
//////    phaseThreeCC: Boolean,
//////    phaseThreeBoundSeeMore: Boolean = true,
//////    onThreePhaseLevelClicked: () -> Unit,
//////    onThreePhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onThreePhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onThreePhaseBoundSeeMoreToggle: () -> Unit = {},
//////
//////    phaseFourLevel: String,
//////    phaseFourTradeable: Int,
//////    phaseFourBound: Int,
//////    phaseFourSMC: Boolean,
//////    phaseFourCC: Boolean,
//////    phaseFourBoundSeeMore: Boolean = true,
//////    onFourPhaseLevelClicked: () -> Unit,
//////    onFourPhaseClearCheckBoxChecked: (Boolean) -> Unit,
//////    onFourPhaseSeeMoreCheckBoxChecked: (Boolean) -> Unit,
//////    onFourPhaseBoundSeeMoreToggle: () -> Unit = {},
//////) {
//////    BossCard(
//////        rotaR = rotaR,
//////        raidBossImg = raidBossImg,
//////        tradeableTotal = tradeableTotal,
//////        boundTotal = boundTotal,
//////        isCompanionMode = isCompanionMode,
//////        onCompanionModeClicked = onCompanionModeClicked,
//////        phaseGoldTextUI = {
//////            FourGoldText(
//////                name = name,
//////                isCompanionMode = isCompanionMode,
//////                onCompanionModeClicked = onCompanionModeClicked,
//////                isGoldCheck = isGoldCheck,
//////                onGoldCheckChanged = onGoldCheckChanged,
//////                phaseOneTradeable = phaseOneTradeable,
//////                phaseOneBound = phaseOneBound,
//////                phaseTwoTradeable = phaseTwoTradeable,
//////                phaseTwoBound = phaseTwoBound,
//////                phaseThreeTradeable = phaseThreeTradeable,
//////                phaseThreeBound = phaseThreeBound,
//////                phaseFourTradeable = phaseFourTradeable,
//////                phaseFourBound = phaseFourBound
//////            )
//////        },
//////        phaseCheckUI = {
//////            BasePhase(
//////                phase = 1,
//////                difficulty = phaseOneLevel,
//////                clearCheck = phaseOneCC,
//////                moreCheck = phaseOneSMC,
//////                isBoundSeeMore = phaseOneBoundSeeMore,
//////                onLevelClicked = { onOnePhaseLevelClicked() },
//////                onClearClicked = { onOnePhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onOnePhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onOnePhaseBoundSeeMoreToggle
//////            )
//////
//////            BasePhase(
//////                phase = 2,
//////                difficulty = phaseTwoLevel,
//////                clearCheck = phaseTwoCC,
//////                moreCheck = phaseTwoSMC,
//////                isBoundSeeMore = phaseTwoBoundSeeMore,
//////                onLevelClicked = { onTwoPhaseLevelClicked() },
//////                onClearClicked = { onTwoPhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onTwoPhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onTwoPhaseBoundSeeMoreToggle
//////            )
//////
//////            BasePhase(
//////                phase = 3,
//////                difficulty = phaseThreeLevel,
//////                clearCheck = phaseThreeCC,
//////                moreCheck = phaseThreeSMC,
//////                isBoundSeeMore = phaseThreeBoundSeeMore,
//////                onLevelClicked = { onThreePhaseLevelClicked() },
//////                onClearClicked = { onThreePhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onThreePhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onThreePhaseBoundSeeMoreToggle
//////            )
//////
//////            BasePhase(
//////                phase = 4,
//////                difficulty = phaseFourLevel,
//////                clearCheck = phaseFourCC,
//////                moreCheck = phaseFourSMC,
//////                isBoundSeeMore = phaseFourBoundSeeMore,
//////                onLevelClicked = { onFourPhaseLevelClicked() },
//////                onClearClicked = { onFourPhaseClearCheckBoxChecked(it) },
//////                onMoreClicked = { onFourPhaseSeeMoreCheckBoxChecked(it) },
//////                onBoundSeeMoreToggle = onFourPhaseBoundSeeMoreToggle
//////            )
//////        }
//////    )
//////}
