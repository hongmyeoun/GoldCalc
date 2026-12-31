package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.homework.ShadowRaidModel
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

class ShadowRaidVM(val character: Character?, val homeworkVM: HomeworkVM? = null): ViewModel() {
    private val sdModel = ShadowRaidModel(character)

    val serca = sdModel.serca
    val belgardin = sdModel.belgardin

    var totalGold by mutableStateOf(0)
    var tradeableGold by mutableStateOf(0)
    var boundGold by mutableStateOf(0)

    fun sumGold() {
        serca.totalGold()
        belgardin.totalGold()
        totalGold = serca.totalGold + belgardin.totalGold
        tradeableGold = serca.tradeableGold + belgardin.tradeableGold
        boundGold = serca.boundGold + belgardin.boundGold
    }

    init {
        sumGold()
    }

    var sercaCheck by mutableStateOf(serca.isChecked)
    var belgardinCheck by mutableStateOf(belgardin.isChecked)

    fun onSercaCheck(adVM: AbyssDungeonVM?, eventVM: EventRaidVM?) {
        sercaCheck = !sercaCheck
        serca.onShowChecked()
        if (!sercaCheck) {
            serca.isGoldCheck = false
        } else {
            onSercaPhaseChanged(adVM, eventVM)
        }
        sumGold()
    }

    fun onBelgardinCheck(adVM: AbyssDungeonVM?, eventVM: EventRaidVM?) {
        belgardinCheck = !belgardinCheck
        belgardin.onShowChecked()
        if (!belgardinCheck) {
            belgardin.isGoldCheck = false
        } else {
            onBelgardinPhaseChanged(adVM, eventVM)
        }
        sumGold()
    }

    fun onSercaGoldCheckChanged(desired: Boolean, adVM: AbyssDungeonVM?, eventVM: EventRaidVM?) {
        if (desired) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(adVM!!, this, eventVM!!, Raid.Name.SERCA) ?: true
            serca.isGoldCheck = allowed
        } else {
            serca.isGoldCheck = false
        }
        sumGold()
    }

    fun onBelgardinGoldCheckChanged(desired: Boolean, adVM: AbyssDungeonVM?, eventVM: EventRaidVM?) {
        if (desired) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(adVM!!, this, eventVM!!, Raid.Name.BELGARDIN) ?: true
            belgardin.isGoldCheck = allowed
        } else {
            belgardin.isGoldCheck = false
        }
        sumGold()
    }

    fun onSercaPhaseChanged(adVM: AbyssDungeonVM?, eventVM: EventRaidVM?) {
        val hasClear = serca.onePhase.clearCheck || serca.twoPhase.clearCheck
        if (hasClear && !serca.isGoldCheck) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(adVM!!, this, eventVM!!, Raid.Name.SERCA) ?: true
            serca.isGoldCheck = allowed
        } else if (!hasClear) {
            serca.isGoldCheck = false
        }
        sumGold()
    }

    fun onBelgardinPhaseChanged(adVM: AbyssDungeonVM?, eventVM: EventRaidVM?) {
        val hasClear = belgardin.onePhase.clearCheck || belgardin.twoPhase.clearCheck
        if (hasClear && !belgardin.isGoldCheck) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(adVM!!, this, eventVM!!, Raid.Name.BELGARDIN) ?: true
            belgardin.isGoldCheck = allowed
        } else if (!hasClear) {
            belgardin.isGoldCheck = false
        }
        sumGold()
    }
}
