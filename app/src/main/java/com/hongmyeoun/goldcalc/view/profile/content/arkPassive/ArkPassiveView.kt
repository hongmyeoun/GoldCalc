package com.hongmyeoun.goldcalc.view.profile.content.arkPassive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.hongmyeoun.goldcalc.model.common.htmlStyledText
import com.hongmyeoun.goldcalc.model.profile.arkpassive.ArkPassive
import com.hongmyeoun.goldcalc.model.profile.arkpassive.ArkPassiveStyle
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.ui.theme.LightGrayTransBG
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.profile.Title
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleBoldWhite12
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.profile.ArkPassiveVM
import com.hongmyeoun.goldcalc.viewModel.profile.ProfileVM

@Composable
fun ArkPassiveNode(
    viewModel: ProfileVM
) {
    val arkPassive by viewModel.arkPassive.collectAsState()

    arkPassive?.let {
        ArkPassiveView(arkPassive = it)
    }
}

@OptIn(ExperimentalGlideComposeApi::class, ExperimentalLayoutApi::class)
@Composable
fun ArkPassiveView(
    arkPassive: ArkPassive,
    viewModel: ArkPassiveVM = viewModel()
) {
    val styles = arkPassive.styles ?: emptyList()
    val totalPoints = arkPassive.stats?.sumOf { it.point } ?: 0
    val showDialog by viewModel.showDialog.collectAsState()

    if (showDialog) {
        Description(viewModel = viewModel)
    }

    Column(
        modifier = Modifier
            .background(LightGrayTransBG, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Title(
            title = "아크 패시브",
            onClick = {}
        )
        Spacer(modifier = Modifier.height(8.dp))

        // 1. 전투 스타일 Horizontal Row Section (6 items, leftmost emphasized as title)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "전투 스타일",
                style = titleBoldWhite12().copy(fontSize = 13.sp, color = Color(0xFFFFD200))
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Horizontal Row of 6 styles (leftmost is title/first style emphasized)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 6) {
                    val style = styles.getOrNull(i)
                    val isFirst = (i == 0)
                    val displayName = if (isFirst) (arkPassive.title ?: style?.name) else style?.name
                    val displayIcon = if (isFirst) (arkPassive.icon ?: style?.icon) else style?.icon
                    val displayTooltip = if (isFirst) style?.tooltip ?: "" else style?.tooltip ?: ""

                    HorizontalStyleNode(
                        style = style,
                        fallbackTitle = displayName,
                        fallbackIcon = displayIcon,
                        isEmphasized = isFirst,
                        onClick = {
                            if (displayName != null && displayIcon != null) {
                                viewModel.showItemDetail(displayName, displayIcon, displayTooltip)
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. 전투 특성 Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "전투 특성 $totalPoints",
                    style = titleBoldWhite12().copy(fontSize = 13.sp, color = Color(0xFFFFD200))
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // 2-column grid of stats
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                arkPassive.stats?.forEach { stat ->
                    Row(
                        modifier = Modifier
                            .width(170.dp)
                            .padding(vertical = 4.dp)
                            .noRippleClickable(onClick = {
                                viewModel.showItemDetail(stat.name, stat.icon, stat.toolTip)
                            }),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlideImage(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                model = stat.icon,
                                contentDescription = "특성 아이콘"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stat.name,
                                style = normalTextStyle(fontSize = 11.sp, color = Color.White)
                            )
                        }
                        Text(
                            text = "${stat.point}P",
                            style = titleBoldWhite12().copy(
                                fontSize = 11.sp,
                                color = if (stat.point == 0) Color.Gray else Color.White
                            )
                        )
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun HorizontalStyleNode(
    style: ArkPassiveStyle?,
    fallbackTitle: String? = null,
    fallbackIcon: String? = null,
    isEmphasized: Boolean = false,
    onClick: () -> Unit
) {
    val name = fallbackTitle ?: style?.name
    val icon = fallbackIcon ?: style?.icon
    val isLearned = if (isEmphasized) true else (style?.isLearned == true)

    val size = if (isEmphasized) 40.dp else 34.dp
    val innerSize = if (isEmphasized) 34.dp else 28.dp

    Column(
        modifier = Modifier
            .width(46.dp)
            .noRippleClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .background(
                    color = if (isEmphasized) Color(0xFF443300) else Color.Transparent,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .border(
                    width = if (isEmphasized) 2.dp else 0.dp,
                    color = if (isEmphasized) Color(0xFFFFD200) else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            icon?.let {
                GlideImage(
                    modifier = Modifier
                        .size(innerSize)
                        .clip(CircleShape),
                    model = it,
                    contentScale = ContentScale.Crop,
                    contentDescription = name
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightGrayTransBG, RoundedCornerShape(4.dp))
                .padding(horizontal = 2.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name ?: "",
                style = normalTextStyle(fontSize = 7.5.sp, color = if (isLearned) Color.White else Color.Gray),
                maxLines = 1
            )
        }
    }
}

@Composable
@OptIn(ExperimentalGlideComposeApi::class)
private fun Description(
    viewModel: ArkPassiveVM
) {
    val name by viewModel.selectedItemName.collectAsState()
    val icon by viewModel.selectedItemIcon.collectAsState()
    val tooltip by viewModel.selectedItemTooltip.collectAsState()

    val (parsedTitle, parsedDesc) = viewModel.parseArkPassiveTooltip(tooltip ?: "")

    Dialog(
        onDismissRequest = { viewModel.onDismissRequest() }
    ) {
        Column(
            modifier = Modifier
                .background(ImageBG, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                icon?.let {
                    GlideImage(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        model = it,
                        contentDescription = "아이콘"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = name ?: parsedTitle,
                    style = titleTextStyle(fontSize = 15.sp, color = Color(0xFFFFD200))
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .background(LightGrayBG, RoundedCornerShape(4.dp))
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = htmlStyledText(parsedDesc.ifEmpty { tooltip ?: "" }),
                    style = normalTextStyle(fontSize = 12.sp),
                    lineHeight = 16.sp,
                    softWrap = true
                )
            }
        }
    }
}
