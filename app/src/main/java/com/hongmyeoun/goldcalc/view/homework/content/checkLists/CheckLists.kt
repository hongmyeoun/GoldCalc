package com.hongmyeoun.goldcalc.view.homework.content.checkLists

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.Labels
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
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
    val currentTabName = Raid.Name.RAID_LIST.getOrNull(viewModel.selectedTab) ?: Raid.Name.SHADOW

    Crossfade(
        targetState = currentTabName,
        label = Labels.Crossfade.Loading
    ) { tabName ->
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            when (tabName) {
                Raid.Name.SHADOW -> {
                    TitleCard(
                        raidImg = R.drawable.shadow_bg,
                        title = "그림자 레이드",
                        iconImg = R.drawable.shadow_icon_s,
                        tradeableGold = sdVM.tradeableGold,
                        boundGold = sdVM.boundGold
                    ) {
                        Shadow(viewModel = sdVM, adVM = adVM, eventVM = eventVM)
                    }
                }

                Raid.Name.ABYSS_DUNGEON -> {
                    TitleCard(
                        raidImg = R.drawable.abyss_dungeon_bg,
                        title = "어비스 던전",
                        iconImg = R.drawable.abyss_dungeon_icon_s,
                        tradeableGold = adVM.tradeableGold,
                        boundGold = adVM.boundGold
                    ) {
                        AbyssDungeon(viewModel = adVM, sdVM = sdVM, eventVM = eventVM)
                    }
                }

                Raid.Name.EVENT -> {
                    if (Raid.IS_EVENT_RAID_OPEN) {
                        TitleCard(
                            tradeableGold = eventVM.tradeableGold,
                            boundGold = eventVM.boundGold
                        ) {
                            Event(viewModel = eventVM, adVM = adVM, sdVM = sdVM)
                        }
                    }
                }

                Raid.Name.ETC -> {
                    ETCGold(
                        viewModel = viewModel,
                        onDone = {
                            val adT = if (adVM.cathedralCheck && adVM.cathedral.isGoldCheck) adVM.cathedral.tradeableGold else 0
                            val adB = if (adVM.cathedralCheck && adVM.cathedral.isGoldCheck) adVM.cathedral.boundGold else 0
                            val sdT = (if (sdVM.sercaCheck && sdVM.serca.isGoldCheck) sdVM.serca.tradeableGold else 0) +
                                    (if (sdVM.belgardinCheck && sdVM.belgardin.isGoldCheck) sdVM.belgardin.tradeableGold else 0)
                            val sdB = (if (sdVM.sercaCheck && sdVM.serca.isGoldCheck) sdVM.serca.boundGold else 0) +
                                    (if (sdVM.belgardinCheck && sdVM.belgardin.isGoldCheck) sdVM.belgardin.boundGold else 0)
                            val evT = if (Raid.IS_EVENT_RAID_OPEN && eventVM.eventCheck && eventVM.event.isGoldCheck) eventVM.event.tradeableGold else 0
                            val evB = if (Raid.IS_EVENT_RAID_OPEN && eventVM.eventCheck && eventVM.event.isGoldCheck) eventVM.event.boundGold else 0

                            viewModel.updateTotalGold(
                                adTradeable = adT,
                                adBound = adB,
                                sdTradeable = sdT,
                                sdBound = sdB,
                                evTradeable = evT,
                                evBound = evB
                            )
                        },
                    )
                }
            }
        }
    }
}
