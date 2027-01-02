package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.constants.raid.RaidClearRewardData
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase.RaidRewardDialog

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun RaidCard(
    bossImg: Int,
    raidName: String = "",
    isRotated: Boolean,
    rotaR: Float,
    onClick: () -> Unit,
    phaseCard: @Composable () -> Unit
) {
    var showRewardDialog by remember { mutableStateOf(false) }
    val hasRewardInfo = RaidClearRewardData.data.containsKey(raidName)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .graphicsLayer {
                rotationY = rotaR
                cameraDistance = 8 * density
            }
            .noRippleClickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = LightGrayBG,
            contentColor = Color.White
        )
    ) {
        if (!isRotated) {
            Box {
                GlideImage(
                    modifier = Modifier.aspectRatio(21f / 9f),
                    contentScale = ContentScale.Crop,
                    model = bossImg,
                    contentDescription = "보스 이미지"
                )
                if (hasRewardInfo) {
                    IconButton(
                        onClick = { showRewardDialog = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "레이드 클리어 보상 정보",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        } else {
            Box {
                phaseCard()
            }
        }
    }

    if (showRewardDialog && hasRewardInfo) {
        RaidRewardDialog(
            raidName = raidName,
            raidBossImg = bossImg,
            initialCompanionMode = true,
            onDismiss = { showRewardDialog = false }
        )
    }
}


//@OptIn(ExperimentalGlideComposeApi::class)
//@Composable
//fun RaidCard(
//    bossImg: Int,
//    isRotated: Boolean,
//    rotaR: Float,
//    onClick: () -> Unit,
//    phaseCard: @Composable () -> Unit
//) {
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(16.dp)
//            .graphicsLayer {
//                rotationY = rotaR
//                cameraDistance = 8 * density
//            }
//            .noRippleClickable { onClick() },
//        shape = RoundedCornerShape(16.dp),
//        elevation = CardDefaults.cardElevation(
//            defaultElevation = 6.dp
//        ),
//        colors = CardDefaults.cardColors(
//            containerColor = LightGrayBG,
//            contentColor = Color.White
//        )
//    ) {
//        if (!isRotated) {
//            GlideImage(
//                modifier = Modifier.aspectRatio(21f / 9f),
//                contentScale = ContentScale.Crop,
//                model = bossImg,
//                contentDescription = "보스 이미지"
//            )
//        } else {
//            phaseCard()
//        }
//    }
//}

@Composable
fun RaidCheckBox(
    name: String,
    modifier: Modifier,
    checked: Boolean,
    onCheckedChange: () -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = name,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.width(8.dp))

        Checkbox(
            checked = checked,
            onCheckedChange = { onCheckedChange() },
            colors = CheckboxDefaults.colors(
                checkedColor = ImageBG,
                uncheckedColor = Color.White, // 테두리 색 변경해줌
                checkmarkColor = Color.White
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RaidCheckLists(
    maxItem: Int,
    checkList: @Composable (Modifier) -> Unit
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(LightGrayBG, RoundedCornerShape(16.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp)),
        maxItemsInEachRow = maxItem
    ) {
        checkList(Modifier.weight(1f))
    }
}
