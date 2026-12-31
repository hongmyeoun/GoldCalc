package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.homework.AbyssDungeonModel
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

class AbyssDungeonVM(val character: Character?, val homeworkVM: HomeworkVM? = null): ViewModel() {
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

    fun onCathedralCheck(sdVM: ShadowRaidVM?, eventVM: EventRaidVM?) {
        cathedralCheck = !cathedralCheck
        cathedral.onShowChecked()
        if (!cathedralCheck) {
            cathedral.isGoldCheck = false
        } else {
            onPhaseChanged(sdVM, eventVM)
        }
        sumGold()
    }

    fun onCathedralGoldCheckChanged(desired: Boolean, sdVM: ShadowRaidVM?, eventVM: EventRaidVM?) {
        if (desired) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(this, sdVM!!, eventVM!!, Raid.Name.CATHEDRAL) ?: true
            cathedral.isGoldCheck = allowed
        } else {
            cathedral.isGoldCheck = false
        }
        sumGold()
    }

    fun onPhaseChanged(sdVM: ShadowRaidVM?, eventVM: EventRaidVM?) {
        val hasClear = cathedral.onePhase.clearCheck || cathedral.twoPhase.clearCheck
        if (hasClear && !cathedral.isGoldCheck) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(this, sdVM!!, eventVM!!, Raid.Name.CATHEDRAL) ?: true
            cathedral.isGoldCheck = allowed
        } else if (!hasClear) {
            cathedral.isGoldCheck = false
        }
        sumGold()
    }
}
