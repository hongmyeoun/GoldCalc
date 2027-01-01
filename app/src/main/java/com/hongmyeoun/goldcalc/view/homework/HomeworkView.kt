package com.hongmyeoun.goldcalc.view.homework

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.hongmyeoun.goldcalc.model.constants.Labels
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.ui.theme.ImageBG
import com.hongmyeoun.goldcalc.view.common.LoadingScreen
import com.hongmyeoun.goldcalc.view.homework.bottomBar.HomeworkBottomBar
import com.hongmyeoun.goldcalc.view.homework.content.HomeworkContent
import com.hongmyeoun.goldcalc.viewModel.homework.AbyssDungeonVM
import com.hongmyeoun.goldcalc.viewModel.homework.EventRaidVM
import com.hongmyeoun.goldcalc.viewModel.homework.HomeworkVM
import com.hongmyeoun.goldcalc.viewModel.homework.ShadowRaidVM
import kotlinx.coroutines.delay

@Composable
fun HomeworkView(
    navController: NavHostController,
    characterRepository: CharacterRepository,
    charName: String
) {
    val context = LocalContext.current
    val marketPriceStorage = remember { MarketPriceStorage(context.applicationContext) }
    val viewModel = remember { HomeworkVM(characterRepository, marketPriceStorage, charName) }
    val character by viewModel.character.collectAsState()

    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(250L)
        isLoading = false
    }

    Crossfade(
        targetState = isLoading,
        label = Labels.Crossfade.Loading
    ) { loading ->
        if (loading) {
            LoadingScreen()
        } else {
            val adVM = remember { AbyssDungeonVM(character, viewModel) }
            val sdVM = remember { ShadowRaidVM(character, viewModel) }
            val eventVM = remember { EventRaidVM(character, viewModel) }

            Homework(
                viewModel = viewModel,
                adVM = adVM,
                sdVM = sdVM,
                eventVM = eventVM,
                navController = navController
            )
        }
    }
}

@Composable
private fun Homework(
    viewModel: HomeworkVM,
    adVM: AbyssDungeonVM,
    sdVM: ShadowRaidVM,
    eventVM: EventRaidVM,
    navController: NavHostController
) {
    if (viewModel.showGoldLimitAlert) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissGoldLimitAlert() },
            title = { Text("알림") },
            text = { Text("주간 골드 보상은 총 2개까지 입니다. 이후는 전부 0골드로 표기가 됩니다.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.dismissGoldLimitAlert() }
                ) {
                    Text("확인")
                }
            }
        )
    }

    LaunchedEffect(
        adVM.totalGold, sdVM.totalGold, eventVM.totalGold,
        viewModel.plusGold, viewModel.minusGold,
        viewModel.boundPlusGold, viewModel.boundMinusGold,
        viewModel.guardianStage, viewModel.isGuardianCheck,
        viewModel.selectedTab,
        adVM.cathedral.isGoldCheck, sdVM.serca.isGoldCheck, sdVM.belgardin.isGoldCheck, eventVM.event.isGoldCheck
    ) {
        val adTradeable = if (adVM.cathedralCheck && adVM.cathedral.isGoldCheck) adVM.cathedral.tradeableGold else 0
        val adBound = if (adVM.cathedralCheck && adVM.cathedral.isGoldCheck) adVM.cathedral.boundGold else 0

        val sdTradeable = (if (sdVM.sercaCheck && sdVM.serca.isGoldCheck) sdVM.serca.tradeableGold else 0) +
                (if (sdVM.belgardinCheck && sdVM.belgardin.isGoldCheck) sdVM.belgardin.tradeableGold else 0)
        val sdBound = (if (sdVM.sercaCheck && sdVM.serca.isGoldCheck) sdVM.serca.boundGold else 0) +
                (if (sdVM.belgardinCheck && sdVM.belgardin.isGoldCheck) sdVM.belgardin.boundGold else 0)

        val evTradeable = if (eventVM.eventCheck && eventVM.event.isGoldCheck) eventVM.event.tradeableGold else 0
        val evBound = if (eventVM.eventCheck && eventVM.event.isGoldCheck) eventVM.event.boundGold else 0

        viewModel.updateTotalGold(
            adTradeable = adTradeable,
            adBound = adBound,
            sdTradeable = sdTradeable,
            sdBound = sdBound,
            evTradeable = evTradeable,
            evBound = evBound
        )
    }

    val scrollState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ImageBG,
        topBar = { HomeworkTopBar(viewModel, navController, scrollState) },
        bottomBar = { HomeworkBottomBar(viewModel, adVM, sdVM, eventVM, navController) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0.dp)
    ) { paddingValues ->
        HomeworkContent(paddingValues, viewModel, scrollState, snackbarHostState, adVM, sdVM, eventVM)
    }
}
