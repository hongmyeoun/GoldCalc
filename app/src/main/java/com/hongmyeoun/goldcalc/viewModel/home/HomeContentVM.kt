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
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.homework.ShadowRaidModel
import com.hongmyeoun.goldcalc.model.homework.WeeklyEtcRewards
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.model.roomDB.character.CheckList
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
    private val marketPriceStorage: MarketPriceStorage,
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
        val char = _character.value
        val weeklyGold = char.weeklyGold
        val boundWeeklyGold = char.boundWeeklyGold

        val plusVal = char.plusGold.toIntOrNull() ?: 0
        val minusVal = char.minusGold.toIntOrNull() ?: 0
        val boundPlusVal = char.boundPlusGold.toIntOrNull() ?: 0
        val boundMinusVal = char.boundMinusGold.toIntOrNull() ?: 0

        val totalTargetVolume = weeklyGold + boundWeeklyGold + plusVal + minusVal + boundPlusVal + boundMinusVal

        val raidTradeable = calcRaidTradeableSum()
        val raidBoundSum = _cathedralBG.value + _sercaBG.value + _belgardinBG.value + _eventBG.value
        val guardianEarned = if (char.etcSetting.isGuardianCleared) getGuardianGold(char) else 0

        val pEarn = if (char.etcSetting.isPlusGoldCleared) plusVal else 0
        val mEarn = if (char.etcSetting.isMinusGoldCleared) minusVal else 0
        val bpEarn = if (char.etcSetting.isBoundPlusGoldCleared) boundPlusVal else 0
        val bmEarn = if (char.etcSetting.isBoundMinusGoldCleared) boundMinusVal else 0

        val completedVolume = raidTradeable + raidBoundSum + guardianEarned + pEarn + mEarn + bpEarn + bmEarn

        _progressPercentage.value = if (totalTargetVolume > 0) {
            (completedVolume.toFloat() / totalTargetVolume.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    var enabled by mutableStateOf(true)

    init {
        getCharacter()
    }

    fun getGuardianGold(character: Character): Int {
        val stage = character.etcSetting.guardianStage
        if (stage <= 0 || !character.etcSetting.isGuardianCheck) return 0
        val gems = WeeklyEtcRewards.GUARDIAN_FRONTIER_GEMS.getOrElse(stage) { 0 }
        val prices = marketPriceStorage.loadPrices()
        val gemPrice = prices["1레벨 광휘의 보석"]?.price ?: 0
        return gems * gemPrice
    }

    // 순수 레이드 유통 골드 합계 반환
    private fun calcRaidTradeableSum(): Int {
        return _cathedralTG.value + _sercaTG.value + _belgardinTG.value + _eventTG.value
    }

    private fun calcTotalGold() {
        val raidTradeable = calcRaidTradeableSum()
        val char = _character.value
        val guardianEarned = if (char.etcSetting.isGuardianCleared) getGuardianGold(char) else 0

        val pVal = char.plusGold.toIntOrNull() ?: 0
        val mVal = char.minusGold.toIntOrNull() ?: 0
        val pEarn = if (char.etcSetting.isPlusGoldCleared) pVal else 0
        val mEarn = if (char.etcSetting.isMinusGoldCleared) mVal else 0
        val activeExtra = pEarn - mEarn
        _extraGold.value = activeExtra

        _totalGold.value = raidTradeable + guardianEarned + activeExtra

        val bpVal = char.boundPlusGold.toIntOrNull() ?: 0
        val bmVal = char.boundMinusGold.toIntOrNull() ?: 0
        val bpEarn = if (char.etcSetting.isBoundPlusGoldCleared) bpVal else 0
        val bmEarn = if (char.etcSetting.isBoundMinusGoldCleared) bmVal else 0
        val activeBoundExtra = bpEarn - bmEarn
        val raidBoundSum = _cathedralBG.value + _sercaBG.value + _belgardinBG.value + _eventBG.value
        _totalBoundGold.value = raidBoundSum + activeBoundExtra

        _remainGold.value = _maxGold.value - _totalGold.value
        _totalGoldPercentage.value = _maxGold.value + _extraGold.value.absoluteValue
        updateProgressPercentage()
    }

    private fun normalizeCheckList(character: Character): Character {
        val checkList = character.checkList

        val abyssDungeon = if (checkList.abyssDungeon.isEmpty()) {
            listOf(RaidList(name = Raid.Name.CATHEDRAL, phases = listOf(Phase(), Phase())))
        } else {
            checkList.abyssDungeon
        }

        val shadow = when {
            checkList.shadow.isEmpty() -> {
                listOf(
                    RaidList(name = Raid.Name.SERCA, phases = listOf(Phase(), Phase())),
                    RaidList(name = Raid.Name.BELGARDIN, phases = listOf(Phase(), Phase()))
                )
            }
            checkList.shadow.size < 2 -> {
                val list = checkList.shadow.toMutableList()
                while (list.size < 2) {
                    val name = if (list.isEmpty()) Raid.Name.SERCA else Raid.Name.BELGARDIN
                    list.add(RaidList(name = name, phases = listOf(Phase(), Phase())))
                }
                list
            }
            else -> checkList.shadow
        }

        val event = if (checkList.event.isEmpty()) {
            listOf(RaidList(name = Raid.Name.EVENT_RAID, phases = listOf(Phase())))
        } else {
            checkList.event
        }

        val newCheckList = CheckList(abyssDungeon = abyssDungeon, shadow = shadow, event = event)
        if (newCheckList != checkList) {
            val updatedChar = character.copy(checkList = newCheckList)
            viewModelScope.launch(Dispatchers.IO) {
                characterRepository.update(updatedChar)
            }
            return updatedChar
        }
        return character
    }

    private fun getCharacter() {
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.getCharacterByName(charName).collect { character ->
                character?.let {
                    val normalized = normalizeCheckList(it)
                    _character.value = normalized
                    getModel(normalized)
                    initTG(normalized)
                }
            }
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
        val serca = _sdModel.value.serca
        val belgardin = _sdModel.value.belgardin
        val cathedral = _abModel.value.cathedral
        val event = _eventModel.value.event

        _sercaTG.value = if (serca.isGoldCheck) {
            when (info.sercaPhase) {
                1 -> serca.onePhase.tradeableGold
                2 -> serca.tradeableGold
                else -> 0
            }
        } else 0
        _sercaBG.value = if (serca.isGoldCheck) {
            when (info.sercaPhase) {
                1 -> serca.onePhase.boundGold
                2 -> serca.boundGold
                else -> 0
            }
        } else 0

        _belgardinTG.value = if (belgardin.isGoldCheck) {
            when (info.belgardinPhase) {
                1 -> belgardin.onePhase.tradeableGold
                2 -> belgardin.tradeableGold
                else -> 0
            }
        } else 0
        _belgardinBG.value = if (belgardin.isGoldCheck) {
            when (info.belgardinPhase) {
                1 -> belgardin.onePhase.boundGold
                2 -> belgardin.boundGold
                else -> 0
            }
        } else 0

        _cathedralTG.value = if (cathedral.isGoldCheck) {
            when (info.cathedralPhase) {
                1 -> cathedral.onePhase.tradeableGold
                2 -> cathedral.tradeableGold
                else -> 0
            }
        } else 0
        _cathedralBG.value = if (cathedral.isGoldCheck) {
            when (info.cathedralPhase) {
                1 -> cathedral.onePhase.boundGold
                2 -> cathedral.boundGold
                else -> 0
            }
        } else 0

        _eventTG.value = if (event.isGoldCheck && info.eventPhase == 1) event.onePhase.tradeableGold else 0
        _eventBG.value = if (event.isGoldCheck && info.eventPhase == 1) event.onePhase.boundGold else 0

        val pVal = character.plusGold.toIntOrNull() ?: 0
        val mVal = character.minusGold.toIntOrNull() ?: 0
        val pEarn = if (character.etcSetting.isPlusGoldCleared) pVal else 0
        val mEarn = if (character.etcSetting.isMinusGoldCleared) mVal else 0
        val activeExtra = pEarn - mEarn
        _extraGold.value = activeExtra

        val guardianEarned = if (character.etcSetting.isGuardianCleared) getGuardianGold(character) else 0
        _totalGold.value = calcRaidTradeableSum() + guardianEarned + activeExtra

        val bpVal = character.boundPlusGold.toIntOrNull() ?: 0
        val bmVal = character.boundMinusGold.toIntOrNull() ?: 0
        val bpEarn = if (character.etcSetting.isBoundPlusGoldCleared) bpVal else 0
        val bmEarn = if (character.etcSetting.isBoundMinusGoldCleared) bmVal else 0
        val activeBoundExtra = bpEarn - bmEarn
        val raidBoundSum = _cathedralBG.value + _sercaBG.value + _belgardinBG.value + _eventBG.value
        _totalBoundGold.value = raidBoundSum + activeBoundExtra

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

    fun onGuardianFrontierClick() {
        val char = _character.value
        val newCleared = !char.etcSetting.isGuardianCleared
        val newEtcSetting = char.etcSetting.copy(isGuardianCleared = newCleared)

        val guardianEarned = if (newCleared) getGuardianGold(char) else 0
        val raidSum = calcRaidTradeableSum()
        val totalEarn = raidSum + guardianEarned

        val updatedChar = char.copy(
            etcSetting = newEtcSetting,
            earnGold = totalEarn
        )
        _character.value = updatedChar
        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.update(updatedChar)
        }
    }

    fun sercaGoldCalc(nowPhase: Int) {
        val serca = _sdModel.value.serca
        _sercaTG.value = if (serca.isGoldCheck) {
            when (nowPhase) {
                1 -> serca.onePhase.tradeableGold
                2 -> serca.tradeableGold
                else -> 0
            }
        } else 0
        _sercaBG.value = if (serca.isGoldCheck) {
            when (nowPhase) {
                1 -> serca.onePhase.boundGold
                2 -> serca.boundGold
                else -> 0
            }
        } else 0

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val raidSum = calcRaidTradeableSum()
            val guardianEarned = if (_character.value.etcSetting.isGuardianCleared) getGuardianGold(_character.value) else 0
            val totalEarn = raidSum + guardianEarned

            val update = _character.value.copy(
                earnGold = totalEarn,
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
        val belgardin = _sdModel.value.belgardin
        _belgardinTG.value = if (belgardin.isGoldCheck) {
            when (nowPhase) {
                1 -> belgardin.onePhase.tradeableGold
                2 -> belgardin.tradeableGold
                else -> 0
            }
        } else 0
        _belgardinBG.value = if (belgardin.isGoldCheck) {
            when (nowPhase) {
                1 -> belgardin.onePhase.boundGold
                2 -> belgardin.boundGold
                else -> 0
            }
        } else 0

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val raidSum = calcRaidTradeableSum()
            val guardianEarned = if (_character.value.etcSetting.isGuardianCleared) getGuardianGold(_character.value) else 0
            val totalEarn = raidSum + guardianEarned

            val update = _character.value.copy(
                earnGold = totalEarn,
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
        val cathedral = _abModel.value.cathedral
        _cathedralTG.value = if (cathedral.isGoldCheck) {
            when (nowPhase) {
                1 -> cathedral.onePhase.tradeableGold
                2 -> cathedral.tradeableGold
                else -> 0
            }
        } else 0
        _cathedralBG.value = if (cathedral.isGoldCheck) {
            when (nowPhase) {
                1 -> cathedral.onePhase.boundGold
                2 -> cathedral.boundGold
                else -> 0
            }
        } else 0

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val raidSum = calcRaidTradeableSum()
            val guardianEarned = if (_character.value.etcSetting.isGuardianCleared) getGuardianGold(_character.value) else 0
            val totalEarn = raidSum + guardianEarned

            val update = _character.value.copy(
                earnGold = totalEarn,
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
        val event = _eventModel.value.event
        _eventTG.value = if (event.isGoldCheck && nowPhase == 1) event.onePhase.tradeableGold else 0
        _eventBG.value = if (event.isGoldCheck && nowPhase == 1) event.onePhase.boundGold else 0

        calcTotalGold()

        viewModelScope.launch(Dispatchers.IO) {
            val raidSum = calcRaidTradeableSum()
            val guardianEarned = if (_character.value.etcSetting.isGuardianCleared) getGuardianGold(_character.value) else 0
            val totalEarn = raidSum + guardianEarned

            val update = _character.value.copy(
                earnGold = totalEarn,
                boundEarnGold = _totalBoundGold.value,
                raidPhaseInfo = _character.value.raidPhaseInfo.copy(
                    eventPhase = nowPhase,
                    eventTotalGold = _eventTG.value + _eventBG.value
                )
            )
            characterRepository.update(update)
        }
    }

    fun onPlusGoldToggle() {
        val char = _character.value
        val pVal = char.plusGold.toIntOrNull() ?: 0
        if (pVal <= 0) return
        val newCleared = !char.etcSetting.isPlusGoldCleared
        val newEtc = char.etcSetting.copy(isPlusGoldCleared = newCleared)

        val guardianEarned = if (char.etcSetting.isGuardianCleared) getGuardianGold(char) else 0
        val raidTradeable = calcRaidTradeableSum()
        val mVal = char.minusGold.toIntOrNull() ?: 0
        val mEarn = if (char.etcSetting.isMinusGoldCleared) mVal else 0
        val pEarn = if (newCleared) pVal else 0
        val activeExtra = pEarn - mEarn

        val updatedEarnGold = raidTradeable + guardianEarned + activeExtra

        val updatedChar = char.copy(
            etcSetting = newEtc,
            earnGold = updatedEarnGold
        )
        _character.value = updatedChar
        calcTotalGold()
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.update(updatedChar)
        }
    }

    fun onMinusGoldToggle() {
        val char = _character.value
        val mVal = char.minusGold.toIntOrNull() ?: 0
        if (mVal <= 0) return
        val newCleared = !char.etcSetting.isMinusGoldCleared
        val newEtc = char.etcSetting.copy(isMinusGoldCleared = newCleared)

        val guardianEarned = if (char.etcSetting.isGuardianCleared) getGuardianGold(char) else 0
        val raidTradeable = calcRaidTradeableSum()
        val pVal = char.plusGold.toIntOrNull() ?: 0
        val pEarn = if (char.etcSetting.isPlusGoldCleared) pVal else 0
        val mEarn = if (newCleared) mVal else 0
        val activeExtra = pEarn - mEarn

        val updatedEarnGold = raidTradeable + guardianEarned + activeExtra

        val updatedChar = char.copy(
            etcSetting = newEtc,
            earnGold = updatedEarnGold
        )
        _character.value = updatedChar
        calcTotalGold()
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.update(updatedChar)
        }
    }

    fun onBoundPlusGoldToggle() {
        val char = _character.value
        val bpVal = char.boundPlusGold.toIntOrNull() ?: 0
        if (bpVal <= 0) return
        val newCleared = !char.etcSetting.isBoundPlusGoldCleared
        val newEtc = char.etcSetting.copy(isBoundPlusGoldCleared = newCleared)

        val bmVal = char.boundMinusGold.toIntOrNull() ?: 0
        val bmEarn = if (char.etcSetting.isBoundMinusGoldCleared) bmVal else 0
        val bpEarn = if (newCleared) bpVal else 0
        val activeBoundExtra = bpEarn - bmEarn

        val raidBoundSum = _cathedralBG.value + _sercaBG.value + _belgardinBG.value + _eventBG.value
        val updatedBoundEarnGold = raidBoundSum + activeBoundExtra

        val updatedChar = char.copy(
            etcSetting = newEtc,
            boundEarnGold = updatedBoundEarnGold
        )
        _character.value = updatedChar
        calcTotalGold()
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.update(updatedChar)
        }
    }

    fun onBoundMinusGoldToggle() {
        val char = _character.value
        val bmVal = char.boundMinusGold.toIntOrNull() ?: 0
        if (bmVal <= 0) return
        val newCleared = !char.etcSetting.isBoundMinusGoldCleared
        val newEtc = char.etcSetting.copy(isBoundMinusGoldCleared = newCleared)

        val bpVal = char.boundPlusGold.toIntOrNull() ?: 0
        val bpEarn = if (char.etcSetting.isBoundPlusGoldCleared) bpVal else 0
        val bmEarn = if (newCleared) bmVal else 0
        val activeBoundExtra = bpEarn - bmEarn

        val raidBoundSum = _cathedralBG.value + _sercaBG.value + _belgardinBG.value + _eventBG.value
        val updatedBoundEarnGold = raidBoundSum + activeBoundExtra

        val updatedChar = char.copy(
            etcSetting = newEtc,
            boundEarnGold = updatedBoundEarnGold
        )
        _character.value = updatedChar
        calcTotalGold()
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.update(updatedChar)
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
