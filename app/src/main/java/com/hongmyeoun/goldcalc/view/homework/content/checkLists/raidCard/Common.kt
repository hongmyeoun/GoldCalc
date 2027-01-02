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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.raid.RaidClearRewardData
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase.RaidRewardDialog

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun RaidCard(
    bossImg: Int,
    raidName: String = "",
    isCompanionMode: Boolean? = null,
    difficultySummary: String = "",
    tradeableTotal: Int = 0,
    boundTotal: Int = 0,
    isGoldCheck: Boolean = true,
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
            .padding(horizontal = 16.dp, vertical = 8.dp)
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
                            .padding(6.dp)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "레이드 클리어 보상 정보",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (raidName.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = raidName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (isCompanionMode != null) {
                                Text(
                                    text = "· ${if (isCompanionMode) "동료" else "파티"}",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                            if (difficultySummary.isNotEmpty()) {
                                Text(
                                    text = "· $difficultySummary",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                        }

                        if (isGoldCheck && (tradeableTotal > 0 || boundTotal > 0)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (tradeableTotal > 0) {
                                    GoldImage(gold = tradeableTotal, isBound = false, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = tradeableTotal.formatWithCommas(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFD54F)
                                    )
                                }
                                if (tradeableTotal > 0 && boundTotal > 0) {
                                    Text(text = "+", fontSize = 11.sp, color = Color.LightGray)
                                }
                                if (boundTotal > 0) {
                                    GoldImage(gold = boundTotal, isBound = true, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = boundTotal.formatWithCommas(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD1C4E9)
                                    )
                                }
                            }
                        } else if (!isGoldCheck) {
                            Text(
                                text = "골드 미수령",
                                fontSize = 11.sp,
                                color = Color(0xFFFF8A80)
                            )
                        }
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

@Composable
fun RaidCheckBox(
    name: String,
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckedChange: () -> Unit
) {
    val borderColor = if (checked) Color(0xFF81C784).copy(alpha = 0.7f) else Color.Gray.copy(alpha = 0.45f)
    val bgColor = if (checked) Color(0xFF252A34) else LightGrayBG.copy(alpha = 0.7f)

    Row(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(50))
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .noRippleClickable { onCheckedChange() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = name,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = if (checked) Color.White else Color.LightGray,
            maxLines = 1
        )
        if (checked) {
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "✓",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF81C784)
            )
        }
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        maxItemsInEachRow = maxItem
    ) {
        checkList(Modifier)
    }
}


//@Composable
//fun RaidCheckBox(
//    name: String,
//    modifier: Modifier,
//    checked: Boolean,
//    onCheckedChange: () -> Unit
//) {
//    Row(
//        modifier = modifier,
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.Center
//    ) {
//        Text(
//            text = name,
//            fontWeight = FontWeight.Bold,
//            fontSize = 14.sp,
//            color = Color.White
//        )
//        Spacer(modifier = Modifier.width(4.dp))
//
//        Checkbox(
//            modifier = Modifier.size(36.dp),
//            checked = checked,
//            onCheckedChange = { onCheckedChange() },
//            colors = CheckboxDefaults.colors(
//                checkedColor = ImageBG,
//                uncheckedColor = Color.White,
//                checkmarkColor = Color.White
//            )
//        )
//    }
//}

//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//fun RaidCheckLists(
//    maxItem: Int,
//    checkList: @Composable (Modifier) -> Unit
//) {
//    FlowRow(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(horizontal = 16.dp, vertical = 8.dp)
//            .background(LightGrayBG, RoundedCornerShape(12.dp))
//            .border(1.dp, Color.LightGray.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
//        maxItemsInEachRow = maxItem
//    ) {
//        checkList(Modifier.weight(1f))
//    }
//}

//package com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.ExperimentalLayoutApi
//import androidx.compose.foundation.layout.FlowRow
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.aspectRatio
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Info
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.Checkbox
//import androidx.compose.material3.CheckboxDefaults
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.graphicsLayer
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
//import com.bumptech.glide.integration.compose.GlideImage
//import com.hongmyeoun.goldcalc.model.constants.raid.RaidClearRewardData
//import com.hongmyeoun.goldcalc.ui.theme.ImageBG
//import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
//import com.hongmyeoun.goldcalc.view.common.noRippleClickable
//import com.hongmyeoun.goldcalc.view.homework.content.checkLists.raidCard.phase.RaidRewardDialog
//
//@OptIn(ExperimentalGlideComposeApi::class)
//@Composable
//fun RaidCard(
//    bossImg: Int,
//    raidName: String = "",
//    isRotated: Boolean,
//    rotaR: Float,
//    onClick: () -> Unit,
//    phaseCard: @Composable () -> Unit
//) {
//    var showRewardDialog by remember { mutableStateOf(false) }
//    val hasRewardInfo = RaidClearRewardData.data.containsKey(raidName)
//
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
//            Box {
//                GlideImage(
//                    modifier = Modifier.aspectRatio(21f / 9f),
//                    contentScale = ContentScale.Crop,
//                    model = bossImg,
//                    contentDescription = "보스 이미지"
//                )
//                if (hasRewardInfo) {
//                    IconButton(
//                        onClick = { showRewardDialog = true },
//                        modifier = Modifier
//                            .align(Alignment.TopEnd)
//                            .padding(8.dp)
//                            .size(28.dp)
//                    ) {
//                        Icon(
//                            imageVector = Icons.Filled.Info,
//                            contentDescription = "레이드 클리어 보상 정보",
//                            tint = Color.White,
//                            modifier = Modifier.size(24.dp)
//                        )
//                    }
//                }
//            }
//        } else {
//            Box {
//                phaseCard()
//            }
//        }
//    }
//
//    if (showRewardDialog && hasRewardInfo) {
//        RaidRewardDialog(
//            raidName = raidName,
//            raidBossImg = bossImg,
//            initialCompanionMode = true,
//            onDismiss = { showRewardDialog = false }
//        )
//    }
//}
//
//
//@Composable
//fun RaidCheckBox(
//    name: String,
//    modifier: Modifier,
//    checked: Boolean,
//    onCheckedChange: () -> Unit
//) {
//    Row(
//        modifier = modifier,
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.Center
//    ) {
//        Text(
//            text = name,
//            fontWeight = FontWeight.Bold,
//            color = Color.White
//        )
//        Spacer(modifier = Modifier.width(8.dp))
//
//        Checkbox(
//            checked = checked,
//            onCheckedChange = { onCheckedChange() },
//            colors = CheckboxDefaults.colors(
//                checkedColor = ImageBG,
//                uncheckedColor = Color.White, // 테두리 색 변경해줌
//                checkmarkColor = Color.White
//            )
//        )
//    }
//}
//
//@OptIn(ExperimentalLayoutApi::class)
//@Composable
//fun RaidCheckLists(
//    maxItem: Int,
//    checkList: @Composable (Modifier) -> Unit
//) {
//    FlowRow(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(16.dp)
//            .background(LightGrayBG, RoundedCornerShape(16.dp))
//            .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp)),
//        maxItemsInEachRow = maxItem
//    ) {
//        checkList(Modifier.weight(1f))
//    }
//}
