package com.hongmyeoun.goldcalc.view.home.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.ui.theme.LightGrayBG
import com.hongmyeoun.goldcalc.view.home.content.contentItem.ContentItem
import com.hongmyeoun.goldcalc.viewModel.home.HomeContentVM
import com.hongmyeoun.goldcalc.viewModel.home.HomeVM

@Composable
fun ListContent(
    paddingValues: PaddingValues,
    characterList: List<Character>,
    characterRepository: CharacterRepository,
    navController: NavHostController,
    isLoading: Boolean,
    viewModel: HomeVM
) {
    val context = LocalContext.current
    val marketPriceStorage = remember { MarketPriceStorage(context) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBG)
            .padding(paddingValues)
    ) {
        item {
            ExpeditionIncomeCard(viewModel = viewModel)
        }
        items(characterList, key = { item -> item.name }) {
            val characterName = it.name
            val characterCardVM = remember(characterName) { HomeContentVM(characterRepository, marketPriceStorage, characterName) }

            ContentItem(
                navController = navController,
                cardViewModel = characterCardVM,
                isLoading = isLoading,
                isListView = true
            )
        }
    }
}
