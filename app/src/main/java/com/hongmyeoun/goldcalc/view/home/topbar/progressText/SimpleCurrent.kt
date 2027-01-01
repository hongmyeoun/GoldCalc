package com.hongmyeoun.goldcalc.view.home.topbar.progressText

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.common.toPercentage
import com.hongmyeoun.goldcalc.model.constants.viewConst.Home
import com.hongmyeoun.goldcalc.model.lostArkApi.CharacterResourceMapper
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.ui.theme.CharacterEmblemBG
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.home.HomeVM

@Composable
fun SimpleCurrent(viewModel: HomeVM) {
    Dialog(onDismissRequest = { viewModel.onDismissRequest() }) {
        val configuration = LocalConfiguration.current
        val screenHeight = configuration.screenHeightDp.dp
        val maxColumnHeight = (screenHeight * 0.8f) // 화면 높이의 80%

        Column(
            modifier = Modifier
                .background(LightGrayBG, RoundedCornerShape(16.dp))
                .heightIn(max = maxColumnHeight)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CurrentTop()
            CurrentContents(viewModel)
        }
    }
}

@Composable
private fun CurrentTop() {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = Home.CURRENT_HW,
        textAlign = TextAlign.Center,
        style = titleTextStyle(fontSize = 20.sp)
    )
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun CurrentContents(viewModel: HomeVM) {
    val characterList by viewModel.characters.collectAsState()
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(characterList, key = { item -> item.name }) {
            Content(it)
        }
    }
}

@Composable
private fun Content(character: Character) {
    val plusVal = character.plusGold.toIntOrNull() ?: 0
    val minusVal = character.minusGold.toIntOrNull() ?: 0
    val boundPlusVal = character.boundPlusGold.toIntOrNull() ?: 0
    val boundMinusVal = character.boundMinusGold.toIntOrNull() ?: 0

    val adjustedTradeableMax = (character.weeklyGold + plusVal - minusVal).coerceAtLeast(0)
    val adjustedBoundMax = (character.boundWeeklyGold + boundPlusVal - boundMinusVal).coerceAtLeast(0)

    val totalTargetVolume = character.weeklyGold + character.boundWeeklyGold + plusVal + minusVal + boundPlusVal + boundMinusVal

    val activeNetExtra = (if (character.etcSetting.isPlusGoldCleared) plusVal else 0) - (if (character.etcSetting.isMinusGoldCleared) minusVal else 0)
    val pureTradeableEarned = character.earnGold - activeNetExtra

    val activeNetBoundExtra = (if (character.etcSetting.isBoundPlusGoldCleared) boundPlusVal else 0) - (if (character.etcSetting.isBoundMinusGoldCleared) boundMinusVal else 0)
    val pureBoundEarned = character.boundEarnGold - activeNetBoundExtra

    val completedExtraVolume = (if (character.etcSetting.isPlusGoldCleared) plusVal else 0) +
            (if (character.etcSetting.isMinusGoldCleared) minusVal else 0) +
            (if (character.etcSetting.isBoundPlusGoldCleared) boundPlusVal else 0) +
            (if (character.etcSetting.isBoundMinusGoldCleared) boundMinusVal else 0)

    val completedVolume = pureTradeableEarned + pureBoundEarned + completedExtraVolume

    val percentage = if (totalTargetVolume > 0) {
        (completedVolume.toFloat() / totalTargetVolume.toFloat()).coerceIn(0f, 1f)
    } else {
        0.0f
    }

    Column(
        modifier = Modifier
            .background(
                color = ImageBG,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1.5f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(CharacterEmblemBG),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        modifier = Modifier.size(35.dp).padding(3.dp),
                        contentScale = ContentScale.Crop,
                        model = CharacterResourceMapper.getCharacterEmblemURL(character.className),
                        colorFilter = ColorFilter.tint(Color.White),
                        contentDescription = "직업군"
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = character.serverName,
                        fontSize = 10.sp,
                        color = Color.LightGray
                    )

                    Text(
                        text = character.name,
                        fontSize = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = character.className,
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = character.itemLevel,
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 유통 골드 줄
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${character.earnGold.formatWithCommas()} / ${adjustedTradeableMax.formatWithCommas()}",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        GoldImage(gold = character.earnGold, isBound = false, modifier = Modifier.size(16.dp))
                    }

                    // 귀속 골드 줄 (adjustedBoundMax > 0 || character.boundEarnGold > 0일 때만)
                    if (adjustedBoundMax > 0 || character.boundEarnGold > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${character.boundEarnGold.formatWithCommas()} / ${adjustedBoundMax.formatWithCommas()}",
                                color = Color(0xFFD1C4E9),
                                fontSize = 12.sp
                            )
                            GoldImage(gold = character.boundEarnGold, isBound = true, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(contentAlignment = Alignment.Center) {
            LinearProgressIndicator(
                modifier = Modifier
                    .height(16.dp)
                    .fillMaxWidth()
                    .border(
                        width = 0.5f.dp,
                        color = Color.Gray,
                        shape = RoundedCornerShape(16.dp)
                    ),
                progress = percentage,
                color = CharacterEmblemBG,
                trackColor = Color.Transparent,
                strokeCap = StrokeCap.Round
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp),
                text = percentage.toPercentage(),
                textAlign = TextAlign.End,
                style = normalTextStyle(fontSize = 11.sp)
            )
        }
    }
}
