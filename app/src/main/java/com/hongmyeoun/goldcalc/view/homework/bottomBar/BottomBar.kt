package com.hongmyeoun.goldcalc.view.homework.bottomBar

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.constants.viewConst.ButtonText
import com.hongmyeoun.goldcalc.model.constants.viewConst.Homework
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.navigation.Screen
import com.hongmyeoun.goldcalc.ui.theme.GreenQual
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.GoldImage
import com.hongmyeoun.goldcalc.view.profile.normalTextStyle
import com.hongmyeoun.goldcalc.view.profile.titleTextStyle
import com.hongmyeoun.goldcalc.viewModel.homework.AbyssDungeonVM
import com.hongmyeoun.goldcalc.viewModel.homework.EventRaidVM
import com.hongmyeoun.goldcalc.viewModel.homework.HomeworkVM
import com.hongmyeoun.goldcalc.viewModel.homework.ShadowRaidVM

@Composable
fun HomeworkBottomBar(
    viewModel: HomeworkVM,
    adVM: AbyssDungeonVM,
    sdVM: ShadowRaidVM,
    eventVM: EventRaidVM,
    navController: NavHostController
) {
    if (viewModel.expanded) {
        Summary(viewModel, adVM, sdVM, eventVM, navController)
    }

    BottomBar(
        viewModel = viewModel,
        navController = navController
    ) { viewModel.onDoneClick(adVM, sdVM, eventVM) }
}


@Composable
private fun BottomBar(
    viewModel: HomeworkVM,
    navController: NavHostController,
    onDoneClicked: () -> Unit
) {
    val character by viewModel.character.collectAsState()

    val borderPadding = if (viewModel.expanded) Modifier
        .padding(
            start = 16.dp,
            end = 8.dp,
            bottom = 16.dp,
            top = 16.dp
        ) else Modifier.padding(start = 16.dp, end = 8.dp, bottom = 16.dp)

    var dragOffsetY by remember { mutableStateOf(0f) }
    val threshold = 100f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = LightGrayBG,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            .clip(shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        dragOffsetY += dragAmount.y

                        // 드래그된 거리가 임계값을 초과하면 expand 호출
                        if (dragOffsetY < -threshold) {
                            viewModel.expand()
                        }
                    }
                )
            }
            .then(borderPadding)
    ) {
        DragDerivationIcon()

        BottomBarTexts(character, viewModel, navController, onDoneClicked)
    }
}

@Composable
fun BottomBarTexts(
    character: Character?,
    viewModel: HomeworkVM,
    navController: NavHostController,
    onDoneClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 1. 왼쪽: 변경 전 -> 변경 후 골드 영역 (하단 기준으로 정렬해 화살표 위치를 두 골드 줄 사이에 맞춤)
        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            // 변경 전: 기존에 설정되어 있던 주간 목표 골드 (유통 / 귀속)
            GoldText(
                beforeOrAfter = Homework.BEFORE,
                tradeableGold = character?.weeklyGold ?: 0,
                boundGold = character?.boundWeeklyGold ?: 0
            )
            Spacer(modifier = Modifier.width(10.dp))

            // 화살표
            Box(
                modifier = Modifier.height(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    modifier = Modifier.size(20.dp),
                    imageVector = Icons.Default.ArrowForward,
                    tint = Color.White,
                    contentDescription = "화살표"
                )
            }
            Spacer(modifier = Modifier.width(10.dp))

            // 변경 후: 레이드 추가/취소 후 새롭게 계산된 주간 목표 골드 (유통 / 귀속)
            GoldText(
                beforeOrAfter = Homework.AFTER,
                tradeableGold = viewModel.afterTradeableGold,
                boundGold = viewModel.afterBoundGold
            )
        }

        // 2. 가운데: 남은 공간을 밀어내어 버튼을 오른쪽 끝에 고정
        Spacer(modifier = Modifier.weight(1f))

        // 3. 오른쪽: 취소 / 완료 버튼 영역
        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                onClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Homework.route) {
                            inclusive = true
                        }
                    }
                }
            ) {
                Text(ButtonText.CANCEL, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))

            Button(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenQual,
                    contentColor = Color.White
                ),
                onClick = {
                    onDoneClicked()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Homework.route) {
                            inclusive = true
                        }
                    }
                }
            ) {
                Text(text = ButtonText.CONFIRM, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun DragDerivationIcon() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(4.dp)
                .background(
                    color = Color.LightGray,
                    shape = RoundedCornerShape(16.dp)
                )
                .align(Alignment.Center)
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
fun GoldText(
    beforeOrAfter: String,
    tradeableGold: Int,
    boundGold: Int
) {
    Column {
        Text(
            text = "변경 $beforeOrAfter",
            style = titleTextStyle(fontSize = 15.sp)
        )
        Spacer(modifier = Modifier.height(4.dp))

        // 1. 유통 골드 줄
        GoldRow(gold = tradeableGold, isBound = false)

        Spacer(modifier = Modifier.height(4.dp))

        // 2. 귀속 골드 줄
        GoldRow(gold = boundGold, isBound = true)
    }
}

@Composable
private fun GoldRow(gold: Int, isBound: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        GoldImage(
            gold = gold,
            isBound = isBound,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = gold.formatWithCommas(),
            style = normalTextStyle(fontSize = 17.sp),
            maxLines = 1,
            softWrap = false
        )
    }
}