package com.hongmyeoun.goldcalc.viewModel.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongmyeoun.goldcalc.R
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.homework.AbyssDungeonModel
import com.hongmyeoun.goldcalc.model.homework.EventRaidModel
import com.hongmyeoun.goldcalc.model.homework.ShadowRaidModel
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.model.roomDB.character.Phase
import com.hongmyeoun.goldcalc.model.roomDB.character.RaidList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.absoluteValue

class HomeContentVM @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val charName: String
) : ViewModel() {
    private val _character = MutableStateFlow(Character())
    val character: StateFlow<Character> = _character

    private val _abModel = MutableStateFlow(AbyssDungeonModel(null))
    private val _sdModel = MutableStateFlow(ShadowRaidModel(null))
    private val _eventModel = MutableStateFlow(EventRaidModel(null))

    // 기존 _totalGold 아래에 귀속 획득 골드 StateFlow 추가
    private val _totalGold = MutableStateFlow(0)
    val totalGold: StateFlow<Int> = _totalGold

    private val _totalBoundGold = MutableStateFlow(0)
    val totalBoundGold: StateFlow<Int> = _totalBoundGold

    private val _extraGold = MutableStateFlow(0)
    private val _remainGold = MutableStateFlow(0)

    private val _totalGoldPercentage = MutableStateFlow(0)

    // 레이드별 유통(TG) / 귀속(BG) 획득 골드
    private val _cathedralTG = MutableStateFlow(0)
    private val _cathedralBG = MutableStateFlow(0)

    private val _sercaTG = MutableStateFlow(0)
    private val _sercaBG = MutableStateFlow(0)

    private val _belgardinTG = MutableStateFlow(0)
    private val _belgardinBG = MutableStateFlow(0)

    private val _eventTG = MutableStateFlow(0)
    private val _eventBG = MutableStateFlow(0)

    private val _maxGold = MutableStateFlow(0)

    private val _progressPercentage = MutableStateFlow(0f)
    val progressPercentage: StateFlow<Float> = _progressPercentage

    private fun updateProgressPercentage() {
        _progressPercentage.value =
            if (_maxGold.value != 0) 1 - (_remainGold.value.toFloat() / _totalGoldPercentage.value) else 0.0f
    }

    var enabled by mutableStateOf(true)

    init {
        getCharacter()
    }

    // 순수 레이드 유통 골드 합계 반환
    private fun calcRaidTradeableSum(): Int {
        return _cathedralTG.value + _sercaTG.value + _belgardinTG.value + _eventTG.value
    }

    private fun calcTotalGold() {
        val raidTradeable = calcRaidTradeableSum()
        _totalGold.value = raidTradeable + _extraGold.value
        _totalBoundGold.value =
            _cathedralBG.value + _sercaBG.value + _belgardinBG.value + _eventBG.value

        _remainGold.value = _maxGold.value - _totalGold.value
        updateProgressPercentage()
    }

    private fun getCharacter() {
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.getCharacterByName(charName).collect { character ->
                character?.let { // 이걸 안하면 삭제시 없는 페이지에 없는 character(null)값이 들어와서 객체들을 불러오지 못해 튕김
                    if (it.checkList.shadow.isEmpty()) {
                        val serca = RaidList(
                            name = Raid.Name.SERCA,
                            phases = listOf(Phase(), Phase())
                        )

                        val update = it.checkList.shadow.toMutableList()
                        update.add(serca)

                        val updateCheckList = it.checkList.copy(shadow = update)
                        val updateChar = it.copy(checkList = updateCheckList)

                        characterRepository.update(updateChar)
                        _character.value = updateChar
                        getModel(updateChar)
                    } else if (it.checkList.abyssDungeon.size < 3) {
                        val cathedral = RaidList(
                            name = Raid.Name.CATHEDRAL,
                            phases = listOf(Phase(), Phase())
                        )

                        val update = it.checkList.abyssDungeon.toMutableList()
                        update.add(cathedral)

                        val updateCheckList = it.checkList.copy(abyssDungeon = update)
                        val updateChar = it.copy(checkList = updateCheckList)

                        characterRepository.update(updateChar)
                        _character.value = updateChar
                        getModel(updateChar)
                    } else if (it.checkList.shadow.size < 2) {
                        val belgardin = RaidList(
                            name = Raid.Name.BELGARDIN,
                            phases = listOf(Phase(), Phase())
                        )

                        val update = it.checkList.shadow.toMutableList()
                        update.add(belgardin)

                        val updateCheckList = it.checkList.copy(shadow = update)
                        val updateChar = it.copy(checkList = updateCheckList)

                        characterRepository.update(updateChar)
                    } else {
                        val newInfo = ensureRaidPhaseInfoUpdated(it)
                        _character.value = newInfo
                        getModel(newInfo)
                    }
                }
                initTG(_character.value)
            }
        }
    }

    private fun ensureRaidPhaseInfoUpdated(character: Character): Character {
        val oldInfo = character.raidPhaseInfo
        return if (oldInfo.eventPhase == 0 && oldInfo.eventTotalGold == 0) {
            character.copy(
                raidPhaseInfo = oldInfo.copy(
                    eventPhase = 0,
                    eventTotalGold = 0
                )
            )
        } else {
            character
        }
    }

    fun onAvatarClick(character: Character?) {
        character?.let {
            viewModelScope.launch(Dispatchers.IO) {
                val nextMode = if (!character.characterImage.isNullOrEmpty()) {
                    // 아바타가 있으면 0 -> 1 -> 2 -> 0 순환
                    (character.avatarImage + 1) % 3
                } else {
                    // 아바타가 없으면 1 <-> 2 순환
                    if (character.avatarImage == 1) 2 else 1
                }

                val avatarImgUpdate = character.copy(avatarImage = nextMode)
                characterRepository.update(avatarImgUpdate)
            }
        }
    }

    fun initTG(character: Character) {
        val info = character.raidPhaseInfo

        _sercaTG.value = when (info.sercaPhase) {
            1 -> _sdModel.value.serca.onePhase.tradeableGold
            2 -> _sdModel.value.serca.tradeableGold
            else -> 0
        }
        _sercaBG.value = when (info.sercaPhase) {
            1 -> _sdModel.value.serca.onePhase.boundGold
            2 -> _sdModel.value.serca.boundGold
            else -> 0
        }

        _belgardinTG.value = when (info.belgardinPhase) {
            1 -> _sdModel.value.belgardin.onePhase.tradeableGold
            2 -> _sdModel.value.belgardin.tradeableGold
            else -> 0
        }
        _belgardinBG.value = when (info.belgardinPhase) {
            1 -> _sdModel.value.belgardin.onePhase.boundGold
            2 -> _sdModel.value.belgardin.boundGold
            else -> 0
        }

        _cathedralTG.value = when (info.cathedralPhase) {
            1 -> _abModel.value.cathedral.onePhase.tradeableGold
            2 -> _abModel.value.cathedral.tradeableGold
            else -> 0
        }
        _cathedralBG.value = when (info.cathedralPhase) {
            1 -> _abModel.value.cathedral.onePhase.boundGold
            2 -> _abModel.value.cathedral.boundGold
            else -> 0
        }

        _eventTG.value =
            if (info.eventPhase == 1) _eventModel.value.event.onePhase.tradeableGold else 0
        _eventBG.value = if (info.eventPhase == 1) _eventModel.value.event.onePhase.boundGold else 0

        _extraGold.value =
            (character.plusGold.toIntOrNull() ?: 0) - (character.minusGold.toIntOrNull() ?: 0)
        _totalGold.value = character.earnGold + _extraGold.value
        _totalBoundGold.value = character.boundEarnGold

        _maxGold.value = character.weeklyGold
        _remainGold.value = _maxGold.value - _totalGold.value
        _totalGoldPercentage.value = _maxGold.value + _extraGold.value.absoluteValue

        updateProgressPercentage()
    }

    private fun getModel(character: Character) {
        _abModel.value = AbyssDungeonModel(character)
        _sdModel.value = ShadowRaidModel(character)
        _eventModel.value = EventRaidModel(character)
    }

    fun phaseCalc(phases: List<Phase>): Int {
        var phase = 1
        for (index in phases.indices) {
            if (phases[index].isClear) {
                phase = index + 1
            } else {
                break
            }
        }
        return phase
    }

    fun sercaGoldCalc(nowPhase: Int) {
        _sercaTG.value = when (nowPhase) {
            1 -> _sdModel.value.serca.onePhase.tradeableGold
            2 -> _sdModel.value.serca.tradeableGold
            else -> 0
        }
        _sercaBG.value = when (nowPhase) {
            1 -> _sdModel.value.serca.onePhase.boundGold
            2 -> _sdModel.value.serca.boundGold
            else -> 0
        }

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val update = _character.value.copy(
                earnGold = calcRaidTradeableSum(),
                boundEarnGold = _totalBoundGold.value,
                raidPhaseInfo = _character.value.raidPhaseInfo.copy(
                    sercaPhase = nowPhase,
                    sercaTotalGold = _sercaTG.value + _sercaBG.value
                )
            )
            characterRepository.update(update)
        }
    }

    fun belgardinGoldCalc(nowPhase: Int) {
        _belgardinTG.value = when (nowPhase) {
            1 -> _sdModel.value.belgardin.onePhase.tradeableGold
            2 -> _sdModel.value.belgardin.tradeableGold
            else -> 0
        }
        _belgardinBG.value = when (nowPhase) {
            1 -> _sdModel.value.belgardin.onePhase.boundGold
            2 -> _sdModel.value.belgardin.boundGold
            else -> 0
        }

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val update = _character.value.copy(
                earnGold = calcRaidTradeableSum(),
                boundEarnGold = _totalBoundGold.value,
                raidPhaseInfo = _character.value.raidPhaseInfo.copy(
                    belgardinPhase = nowPhase,
                    belgardinTotalGold = _belgardinTG.value + _belgardinBG.value
                )
            )
            characterRepository.update(update)
        }
    }

    fun cathedralGoldCalc(nowPhase: Int) {
        _cathedralTG.value = when (nowPhase) {
            1 -> _abModel.value.cathedral.onePhase.tradeableGold
            2 -> _abModel.value.cathedral.tradeableGold
            else -> 0
        }
        _cathedralBG.value = when (nowPhase) {
            1 -> _abModel.value.cathedral.onePhase.boundGold
            2 -> _abModel.value.cathedral.boundGold
            else -> 0
        }

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val update = _character.value.copy(
                earnGold = calcRaidTradeableSum(),
                boundEarnGold = _totalBoundGold.value,
                raidPhaseInfo = _character.value.raidPhaseInfo.copy(
                    cathedralPhase = nowPhase,
                    cathedralTotalGold = _cathedralTG.value + _cathedralBG.value
                )
            )
            characterRepository.update(update)
        }
    }

    fun eventGoldCalc(nowPhase: Int) {
        _eventTG.value = if (nowPhase == 1) _eventModel.value.event.onePhase.tradeableGold else 0
        _eventBG.value = if (nowPhase == 1) _eventModel.value.event.onePhase.boundGold else 0

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val update = _character.value.copy(
                earnGold = calcRaidTradeableSum(),
                boundEarnGold = _totalBoundGold.value,
                raidPhaseInfo = _character.value.raidPhaseInfo.copy(
                    eventPhase = nowPhase,
                    eventTotalGold = _eventTG.value + _eventBG.value
                )
            )
            characterRepository.update(update)
        }
    }

}

class GoldContentStateVM(initPhase: Int) : ViewModel() {
    var nowPhase by mutableStateOf(initPhase)

    fun onClicked(phase: Int): Int {
        if (nowPhase == phase) {
            nowPhase = 0
        } else {
            nowPhase += 1
        }
        return nowPhase
    }

    fun raidImg(raidName: String): Int {
        return when (raidName) {
            Raid.Name.SERCA -> R.drawable.shadow_serca
            Raid.Name.BELGARDIN -> R.drawable.shadow_belgardin
            Raid.Name.CATHEDRAL -> R.drawable.abyss_dungeon_cathedral
            Raid.Name.EVENT_RAID -> R.drawable.event
            else -> R.drawable.kazeroth_echidna
        }
    }
}
