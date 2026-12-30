package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.model.homework.AbyssDungeonModel
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

class AbyssDungeonVM(val character: Character?): ViewModel() {
    private val adModel = AbyssDungeonModel(character)

    val cathedral = adModel.cathedral

    var totalGold by mutableStateOf(0)
    var tradeableGold by mutableStateOf(0)
    var boundGold by mutableStateOf(0)

    fun sumGold(){
        cathedral.totalGold()
        totalGold = cathedral.totalGold
        tradeableGold = cathedral.tradeableGold
        boundGold = cathedral.boundGold
    }

    init {
        sumGold()
    }

    var cathedralCheck by mutableStateOf(cathedral.isChecked)

    fun onCathedralCheck() {
        cathedralCheck = !cathedralCheck
        cathedral.onShowChecked()
        sumGold()
    }
}