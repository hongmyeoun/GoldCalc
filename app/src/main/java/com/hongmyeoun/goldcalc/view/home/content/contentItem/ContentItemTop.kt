package com.hongmyeoun.goldcalc.view.home.content.contentItem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.common.toPercentage
import com.hongmyeoun.goldcalc.model.constants.viewConst.Home
import com.hongmyeoun.goldcalc.model.lostArkApi.CharacterResourceMapper
import com.hongmyeoun.goldcalc.navigation.Screen
import com.hongmyeoun.goldcalc.ui.theme.CharacterEmblemBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.viewModel.home.HomeContentVM

@Composable
fun ContentItemTop(
    navController: NavHostController,
    viewModel: HomeContentVM
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClassAndName(
            navController = navController,
            modifier = Modifier.weight(1.75f), // 왼쪽 여백을 줄여 우측 공간 확보
            viewModel = viewModel
        )
        GoldProgress(
            modifier = Modifier.weight(1.45f), // 6자리 / 6자리 숫자가 한 줄에 들어가도록 확장
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ClassAndName(
    navController: NavHostController,
    modifier: Modifier,
    viewModel: HomeContentVM
) {
    val character by viewModel.character.collectAsState()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(CharacterEmblemBG),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                modifier = Modifier.size(46.dp).padding(6.dp),
                contentScale = ContentScale.Crop,
                model = CharacterResourceMapper.getCharacterEmblemURL(character.className),
                colorFilter = ColorFilter.tint(Color.White),
                contentDescription = "직업군"
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = character.serverName,
                    style = normalTextStyle()
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    modifier = Modifier.size(15.dp),
                    onClick = { navController.navigate(Screen.Homework.moveWithName(character.name)) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        tint = Color.White,
                        contentDescription = "설정",
                    )
                }
            }

            Text(
                text = character.name,
                color = Color.White
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = character.className,
                    style = normalTextStyle()
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = character.itemLevel,
                    style = normalTextStyle()
                )
            }
        }
    }
}

@Composable
fun GoldProgress(
    modifier: Modifier,
    viewModel: HomeContentVM
) {
    Column(
        modifier = modifier.padding(8.dp)
    ) {
        ProgressText(viewModel)

        Spacer(modifier = Modifier.height(10.dp))

        ProgressBar(viewModel)
    }

}

@Composable
private fun ProgressText(
    viewModel: HomeContentVM
) {
    val character by viewModel.character.collectAsState()
    val totalTradeableEarned by viewModel.totalGold.collectAsState()
    val totalBoundEarned by viewModel.totalBoundGold.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        // 유통 골드 줄
        GoldProgressRow(
            maxGold = character.weeklyGold,
            earnedGold = totalTradeableEarned,
            isBound = false,
            textColor = Color.White
        )

        // 귀속 골드 줄
        if (character.boundWeeklyGold > 0 || totalBoundEarned > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            GoldProgressRow(
                maxGold = character.boundWeeklyGold,
                earnedGold = totalBoundEarned,
                isBound = true,
                textColor = Color(0xFFD1C4E9) // 어두운 배경에서도 선명하게 읽히는 연보라/화이트톤
            )
        }
    }
}

@Composable
private fun GoldProgressRow(
    maxGold: Int,
    earnedGold: Int,
    isBound: Boolean,
    textColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End // 아이콘과 숫자가 우측 끝에 나란히 붙도록 정렬
    ) {
        GoldImage(
            gold = maxGold,
            isBound = isBound,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "${earnedGold.formatWithCommas()} / ${maxGold.formatWithCommas()}",
            style = normalTextStyle(fontSize = 13.sp),
            color = textColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun ProgressBar(viewModel: HomeContentVM) {
    val progressPercentage by viewModel.progressPercentage.collectAsState()
    val animatedProgress = animateFloatAsState(
        targetValue = progressPercentage,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
    ).value

    Box(
        contentAlignment = Alignment.Center
    ) {

        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .border(0.3f.dp, Color.Gray, RoundedCornerShape(8.dp)),
            progress = animatedProgress,
            color = CharacterEmblemBG,
            trackColor = Color.Transparent,
            strokeCap = StrokeCap.Round
        )

        Text(
            modifier = Modifier
                .align(Alignment.Center),
            text = Home.PROGRESS,
            style = normalTextStyle(fontSize = 8.sp),
        )

        Text(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 2.dp),
            text = viewModel.progressPercentage.value.toPercentage(),
            style = normalTextStyle(fontSize = 8.sp),
        )
    }
}