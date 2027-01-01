package com.hongmyeoun.goldcalc.view.home.content

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import com.hongmyeoun.goldcalc.model.common.formatWithCommas
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.common.noRippleClickable
import com.hongmyeoun.goldcalc.view.home.content.contentItem.ContentItem
import com.hongmyeoun.goldcalc.viewModel.home.HomeContentVM
import com.hongmyeoun.goldcalc.viewModel.home.HomeVM
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HorizontalPageContent(
    paddingValues: PaddingValues,
    characterList: List<Character>,
    characterRepository: CharacterRepository,
    navController: NavHostController,
    isLoading: Boolean,
    nowRotate: (Boolean) -> Unit,
    viewModel: HomeVM
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { characterList.size })
    val context = LocalContext.current
    val marketPriceStorage = remember { MarketPriceStorage(context) }

//    val targetGold by viewModel.expeditionTargetGold.collectAsState()
//    val earnedGold by viewModel.expeditionEarnedGold.collectAsState()
    var showExpeditionDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBG)
            .padding(paddingValues)
    ) {
        // 배경 레이어: HorizontalPager (화면 전체 높이 100% 사용)
        HorizontalPager(
            modifier = Modifier.fillMaxSize(),
            state = pagerState,
            pageSpacing = 8.dp
        ) { page ->
            val characterName = characterList[page].name
            val characterCardVM = remember(characterName) { HomeContentVM(characterRepository, marketPriceStorage, characterName) }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val pageOffset = (
                                (pagerState.currentPage - page) + pagerState
                                    .currentPageOffsetFraction
                                ).absoluteValue
                        // 옆 투명도
                        alpha = lerp(
                            start = 0.3f,
                            stop = 1f,
                            fraction = 1f - pageOffset.coerceIn(0f, 1f)
                        )

                        // 옆 블록 위아래 배치
                        lerp(
                            start = 1f,
                            stop = 0.8f,
                            fraction = pageOffset.absoluteValue.coerceIn(0f, 1f),
                        ).let {
                            scaleX = it
                            scaleY = it
                        }

                        // 옆 블록 위아래 자연스럽게 애니메이션
                        lerp(
                            start = 1f,
                            stop = 0.8f,
                            fraction = pageOffset.absoluteValue.coerceIn(0f, 1f),
                        ).let {
                            scaleX = it
                            scaleY = it
                            val sign = if (pageOffset > 0) 1 else -1
                            translationX = sign * size.width * (1 - it) / 2
                        }
                    }
            ) {
                ContentItem(
                    navController = navController,
                    cardViewModel = characterCardVM,
                    isLoading = isLoading,
                    isListView = false,
                    nowRotate = { nowRotate(it) }
                )
            }
        }

        // 현재 페이지 표기 및 전체 페이지 표기 (하단 중앙)
        Row(
            Modifier
                .wrapContentHeight()
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pagerState.pageCount) { iteration ->
                val color = if (pagerState.currentPage == iteration) Color.White else Color.LightGray.copy(alpha = 0.5f)
                val size = if (pagerState.currentPage == iteration) 12.dp else 10.dp
                Box(
                    modifier = Modifier
                        .noRippleClickable { scope.launch { pagerState.scrollToPage(iteration) } }
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(color)
                        .size(size)
                )
            }
        }

        // 전경 플로팅 요약 버튼 (상단 중앙)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 8.dp, start = 16.dp, end = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { showExpeditionDialog = true },
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1A1D24).copy(alpha = 0.92f),
                border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.6f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "원정대 주간 수입",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
//                    Text(
//                        text = "${earnedGold.formatWithCommas()} / ${targetGold.formatWithCommas()}G",
//                        fontSize = 12.sp,
//                        color = Color(0xFFFFD54F),
//                        fontWeight = FontWeight.Bold
//                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "상세 보기",
                        tint = Color.LightGray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }

    if (showExpeditionDialog) {
        Dialog(
            onDismissRequest = { showExpeditionDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .background(LightGrayBG, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ExpeditionIncomeCard(viewModel = viewModel, isDialog = true)
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    modifier = Modifier.align(Alignment.End),
                    onClick = { showExpeditionDialog = false }
                ) {
                    Text("닫기", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
