package com.hongmyeoun.goldcalc.view.homework.content.checkLists

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.Labels
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.TitleCard
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.raidContents.AbyssDungeon
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.raidContents.Event
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.raidContents.Shadow
import com.hongmyeoun.goldcalc.viewModel.homework.AbyssDungeonVM
import com.hongmyeoun.goldcalc.viewModel.homework.EventRaidVM
import com.hongmyeoun.goldcalc.viewModel.homework.HomeworkVM
import com.hongmyeoun.goldcalc.viewModel.homework.ShadowRaidVM

@Composable
fun CheckLists(
    viewModel: HomeworkVM,
    adVM: AbyssDungeonVM,
    sdVM: ShadowRaidVM,
    eventVM: EventRaidVM
) {
    Crossfade(
        targetState = viewModel.selectedTab,
        label = Labels.Crossfade.Loading
    ) { selectedTab ->
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> {
                    TitleCard(
                        raidImg = R.drawable.shadow_icon,
                        tradeableGold = sdVM.tradeableGold,
                        boundGold = sdVM.boundGold
                    ) {
                        Shadow(viewModel = sdVM, adVM = adVM, eventVM = eventVM)
                    }
                }

                1 -> {
                    TitleCard(
                        raidImg = R.drawable.abyss_dungeon_icon,
                        tradeableGold = adVM.tradeableGold,
                        boundGold = adVM.boundGold
                    ) {
                        AbyssDungeon(viewModel = adVM, sdVM = sdVM, eventVM = eventVM)
                    }
                }

                2 -> {
                    TitleCard(
                        tradeableGold = eventVM.tradeableGold,
                        boundGold = eventVM.boundGold
                    ) {
                        Event(viewModel = eventVM, adVM = adVM, sdVM = sdVM)
                    }
                }

                3 -> {
                    ETCGold(
                        viewModel = viewModel,
                        onDone = {
                            viewModel.updateTotalGold(
                                adTradeable = adVM.tradeableGold,
                                adBound = adVM.boundGold,
                                sdTradeable = sdVM.tradeableGold,
                                sdBound = sdVM.boundGold,
                                evTradeable = eventVM.tradeableGold,
                                evBound = eventVM.boundGold
                            )
                        },
                    )
                }
            }
        }
    }
}
