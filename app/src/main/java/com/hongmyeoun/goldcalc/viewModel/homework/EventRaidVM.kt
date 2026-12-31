package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.homework.EventRaidModel
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

class EventRaidVM(val character: Character?, val homeworkVM: HomeworkVM? = null): ViewModel() {
    private val eventModel = EventRaidModel(character)

    val event = eventModel.event

    var totalGold by mutableStateOf(0)
    var tradeableGold by mutableStateOf(0)
    var boundGold by mutableStateOf(0)

    fun sumGold() {
        event.totalGold()
        totalGold = event.totalGold
        tradeableGold = event.tradeableGold
        boundGold = event.boundGold
    }

    init {
        sumGold()
    }

    var eventCheck by mutableStateOf(event.isChecked)

    fun onEventCheck(adVM: AbyssDungeonVM?, sdVM: ShadowRaidVM?) {
        eventCheck = !eventCheck
        event.onShowChecked()
        if (!eventCheck) {
            event.isGoldCheck = false
        } else {
            onPhaseChanged(adVM, sdVM)
        }
        sumGold()
    }

    fun onEventGoldCheckChanged(desired: Boolean, adVM: AbyssDungeonVM?, sdVM: ShadowRaidVM?) {
        if (desired) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(adVM!!, sdVM!!, this, Raid.Name.EVENT_RAID) ?: true
            event.isGoldCheck = allowed
        } else {
            event.isGoldCheck = false
        }
        sumGold()
    }

    fun onPhaseChanged(adVM: AbyssDungeonVM?, sdVM: ShadowRaidVM?) {
        val hasClear = event.onePhase.clearCheck
        if (hasClear && !event.isGoldCheck) {
            val allowed = homeworkVM?.canEnableNewGoldCheck(adVM!!, sdVM!!, this, Raid.Name.EVENT_RAID) ?: true
            event.isGoldCheck = allowed
        } else if (!hasClear) {
            event.isGoldCheck = false
        }
        sumGold()
    }
}
