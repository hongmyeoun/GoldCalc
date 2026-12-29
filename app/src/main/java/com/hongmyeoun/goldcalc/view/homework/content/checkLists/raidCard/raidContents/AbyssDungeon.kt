package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.raidContents

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.Labels
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.RaidCard
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.RaidCheckBox
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.RaidCheckLists
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase.TwoPhase
import com.hongmyeoun.goldcalc.viewModel.homework.AbyssDungeonVM

@Composable
fun AbyssDungeon(viewModel: AbyssDungeonVM) {
    var cathedralRotated by remember { mutableStateOf(false) }

    val cathedralRotaR by animateFloatAsState(
        targetValue = if (cathedralRotated) 180f else 0f,
        animationSpec = tween(500),
        label = Labels.Animation.ROTATION
    )

    RaidCheckLists(maxItem = 2) { modifier ->
        RaidCheckBox(
            name = Raid.Name.CATHEDRAL,
            modifier = modifier,
            checked = viewModel.cathedralCheck,
            onCheckedChange = { viewModel.onCathedralCheck() }
        )
    }

    if (viewModel.cathedralCheck) {
        RaidCard(
            bossImg = R.drawable.abyss_dungeon_cathedral,
            isRotated = cathedralRotated,
            rotaR = cathedralRotaR,
            onClick = { cathedralRotated = !cathedralRotated },
            phaseCard = {
                TwoPhase(
                    rotaR = cathedralRotaR,

                    name = viewModel.cathedral.name,
                    raidBossImg = R.drawable.logo_cathedral,
                    totalGold = viewModel.cathedral.totalGold,

                    phaseOneLevel = viewModel.cathedral.onePhase.level,
                    phaseOneGold = viewModel.cathedral.onePhase.totalGold,
                    phaseOneSMC = viewModel.cathedral.onePhase.seeMoreCheck,
                    phaseOneCC = viewModel.cathedral.onePhase.clearCheck,
                    onOnePhaseLevelClicked = {
                        viewModel.cathedral.onePhase.onLevelClicked()
                        viewModel.sumGold()
                    },
                    onOnePhaseClearCheckBoxChecked = {
                        viewModel.cathedral.onePhase.onClearCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onOnePhaseSeeMoreCheckBoxChecked = {
                        viewModel.cathedral.onePhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    },

                    phaseTwoLevel = viewModel.cathedral.twoPhase.level,
                    phaseTwoGold = viewModel.cathedral.twoPhase.totalGold,
                    phaseTwoSMC = viewModel.cathedral.twoPhase.seeMoreCheck,
                    phaseTwoCC = viewModel.cathedral.twoPhase.clearCheck,
                    onTwoPhaseLevelClicked = {
                        viewModel.cathedral.twoPhase.onLevelClicked()
                        viewModel.sumGold()
                    },
                    onTwoPhaseClearCheckBoxChecked = {
                        viewModel.cathedral.twoPhase.onClearCheckBoxClicked(it)
                        viewModel.sumGold()
                    },
                    onTwoPhaseSeeMoreCheckBoxChecked = {
                        viewModel.cathedral.twoPhase.onSeeMoreCheckBoxClicked(it)
                        viewModel.sumGold()
                    }
                )
            }
        )
    }

}