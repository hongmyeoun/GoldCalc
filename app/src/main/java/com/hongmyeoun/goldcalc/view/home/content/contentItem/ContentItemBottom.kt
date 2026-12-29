package com.hongmyeoun.goldcalc.view.home.content.contentItem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.home.GoldContentStateVM
import com.hongmyeoun.goldcalc.viewModel.home.HomeContentVM

@Composable
fun HomeworkProgress(
    viewModel: HomeContentVM,
    isListView: Boolean
) {
    val character by viewModel.character.collectAsState()

    val gridCellSize = if (isListView) 2 else 1

    LazyVerticalGrid(
        columns = GridCells.Fixed(gridCellSize), // 열당 x개의 아이템을 보여주도록 설정
        modifier = Modifier
            .fillMaxSize()
            .heightIn(max = 1000.dp)
            .wrapContentHeight(),
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (character.checkList.event[0].phases[0].isClear) {
            item {
                val eventVM = remember { GoldContentStateVM(character.raidPhaseInfo.eventPhase) }

                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(character.checkList.event[0].phases),
                    raidName = Raid.Name.EVENT_RAID,
                    viewModel = eventVM,
                    isListView = isListView
                ) { viewModel.eventGoldCalc(it) }
            }
        }
        if (character.checkList.shadow[1].phases[0].isClear) {
            item {
                val belgardinVM = remember { GoldContentStateVM(character.raidPhaseInfo.belgardinPhase) }
                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(character.checkList.shadow[1].phases),
                    raidName = Raid.Name.BELGARDIN,
                    viewModel = belgardinVM,
                    isListView = isListView
                ) { viewModel.belgardinGoldCalc(it) }}
        }

        if (character.checkList.abyssDungeon[0].phases[0].isClear) {
            item {
                val cathedarlVM = remember { GoldContentStateVM(character.raidPhaseInfo.cathedralPhase)}

                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(character.checkList.abyssDungeon[2].phases),
                    raidName = Raid.Name.CATHEDRAL,
                    viewModel = cathedarlVM,
                    isListView = isListView,
                ) { viewModel.cathedralGoldCalc(it) }
            }
        }

        if (character.checkList.shadow[0].phases[0].isClear) {
            item {
                val shadowVM = remember { GoldContentStateVM(character.raidPhaseInfo.sercaPhase)}

                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(character.checkList.shadow[0].phases),
                    raidName = Raid.Name.SERCA,
                    viewModel = shadowVM,
                    isListView = isListView,
                ) { viewModel.sercaGoldCalc(it) }
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ProgressState(
    enabled: Boolean,
    phase: Int,
    raidName: String,
    viewModel: GoldContentStateVM,
    isListView: Boolean,
    noReward: Boolean = false,
    rewardCheck: (Boolean) -> Unit = {},
    onClicked: (Int) -> Unit
) {
    val clear = viewModel.nowPhase / phase == 1

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(21f / 9f)
            .clip(shape = RoundedCornerShape(16.dp))
            .clickable(enabled = enabled) {
                onClicked(viewModel.onClicked(phase))
            }
    ) {
        GlideImage(
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.Crop,
            model = viewModel.raidImg(raidName),
            colorFilter = if (clear) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null,
            contentDescription = "보스이미지"
        )

        if (isListView) {
//            val textColor = if (raidName == Raid.Name.KAYANGEL) Color.Black else Color.White

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = raidName,
                    color = Color.Black,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${viewModel.nowPhase}/${phase} 관문",
                    color = Color.Black,
                    fontSize = 12.sp
                )
            }
        } else {
//            val textColor = if (raidName == Raid.Name.KAYANGEL || raidName == Raid.Name.IVORY_TOWER_LONG) Color.Black else Color.White

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = raidName,
                    style = titleTextStyle(color = Color.Black, fontSize = 15.sp)
                )

                Text(
                    text = "${viewModel.nowPhase}/${phase} 관문",
                    style = titleTextStyle(color = Color.Black, fontSize = 13.sp)
                )
            }
        }
    }
}