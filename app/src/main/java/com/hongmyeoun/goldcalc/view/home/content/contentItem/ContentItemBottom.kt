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
import com.hongmyeoun.goldcalc.R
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
        if (character.etcSetting.guardianStage > 0 && character.etcSetting.isGuardianCheck) {
            item {
                GuardianFrontierProgress(
                    enabled = viewModel.enabled,
                    stage = character.etcSetting.guardianStage,
                    isCleared = character.etcSetting.isGuardianCleared,
                    isListView = isListView
                ) {
                    viewModel.onGuardianFrontierClick()
                }
            }
        }

        val eventPhases = if (Raid.IS_EVENT_RAID_OPEN) character.checkList.event.getOrNull(0)?.phases else null
        if (eventPhases?.getOrNull(0)?.isClear == true) {
            item {
                val eventVM = remember { GoldContentStateVM(character.raidPhaseInfo.eventPhase) }

                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(eventPhases),
                    raidName = Raid.Name.EVENT_RAID,
                    viewModel = eventVM,
                    isListView = isListView
                ) { viewModel.eventGoldCalc(it) }
            }
        }
        val belgardinPhases = character.checkList.shadow.getOrNull(1)?.phases
        if (belgardinPhases?.getOrNull(0)?.isClear == true) {
            item {
                val belgardinVM = remember { GoldContentStateVM(character.raidPhaseInfo.belgardinPhase) }
                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(belgardinPhases),
                    raidName = Raid.Name.BELGARDIN,
                    viewModel = belgardinVM,
                    isListView = isListView
                ) { viewModel.belgardinGoldCalc(it) }}
        }

        val cathedralPhases = character.checkList.abyssDungeon.getOrNull(0)?.phases
        if (cathedralPhases?.getOrNull(0)?.isClear == true) {
            item {
                val cathedarlVM = remember { GoldContentStateVM(character.raidPhaseInfo.cathedralPhase)}

                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(cathedralPhases),
                    raidName = Raid.Name.CATHEDRAL,
                    viewModel = cathedarlVM,
                    isListView = isListView,
                ) { viewModel.cathedralGoldCalc(it) }
            }
        }

        val sercaPhases = character.checkList.shadow.getOrNull(0)?.phases
        if (sercaPhases?.getOrNull(0)?.isClear == true) {
            item {
                val shadowVM = remember { GoldContentStateVM(character.raidPhaseInfo.sercaPhase)}

                ProgressState(
                    enabled = viewModel.enabled,
                    phase = viewModel.phaseCalc(sercaPhases),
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
fun GuardianFrontierProgress(
    enabled: Boolean,
    stage: Int,
    isCleared: Boolean,
    isListView: Boolean,
    onClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(21f / 9f)
            .clip(shape = RoundedCornerShape(16.dp))
            .clickable(enabled = enabled) {
                onClicked()
            }
    ) {
        GlideImage(
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.Crop,
            model = R.drawable.event,
            colorFilter = if (isCleared) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null,
            contentDescription = "가디언 프론티어"
        )

        if (isListView) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "가디언 프론티어",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${stage}단계 · ${if (isCleared) "완료" else "미완료"}",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "가디언 프론티어",
                    style = titleTextStyle(color = Color.White, fontSize = 15.sp)
                )

                Text(
                    text = "${stage}단계 · ${if (isCleared) "완료" else "미완료"}",
                    style = titleTextStyle(color = Color.White, fontSize = 13.sp)
                )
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
                    color = Color.White,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${viewModel.nowPhase}/${phase} 관문",
                    color = Color.White,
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
                    style = titleTextStyle(color = Color.White, fontSize = 15.sp)
                )

                Text(
                    text = "${viewModel.nowPhase}/${phase} 관문",
                    style = titleTextStyle(color = Color.White, fontSize = 13.sp)
                )
            }
        }
    }
}
