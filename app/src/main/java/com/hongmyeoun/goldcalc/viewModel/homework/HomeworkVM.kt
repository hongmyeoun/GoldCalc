package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.viewConst.SnackbarMessage
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharArkPassive
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharDetail
import com.hongmyeoun.goldcalc.model.lostArkApi.SearchedCharacterDetail
import com.hongmyeoun.goldcalc.model.profile.arkpassive.ArkPassive
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class HomeworkVM @Inject constructor(
    private val characterRepository: CharacterRepository,
    charName: String
) : ViewModel() {
    private val _character = MutableStateFlow<Character?>(null)
    val character: StateFlow<Character?> = _character

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog
    fun onDismissRequest() {
        _showDialog.value = false
    }

    fun onClicked() {
        _showDialog.value = true
    }

    private val _showDetail = MutableStateFlow(false)
    val showDetail: StateFlow<Boolean> = _showDetail

    fun onShowDetailClicked() {
        _showDetail.value = !_showDetail.value
    }

    var plusGold by mutableStateOf("0")
    var minusGold by mutableStateOf("0")

    var showGoldLimitAlert by mutableStateOf(false)
    private var hasAlertShownInSession = false

    fun dismissGoldLimitAlert() {
        showGoldLimitAlert = false
    }

    fun canEnableNewGoldCheck(
        adVM: AbyssDungeonVM,
        sdVM: ShadowRaidVM,
        eventVM: EventRaidVM,
        excludingRaid: String
    ): Boolean {
        var count = 0
        if (adVM.cathedralCheck && adVM.cathedral.isGoldCheck && excludingRaid != Raid.Name.CATHEDRAL) count++
        if (sdVM.sercaCheck && sdVM.serca.isGoldCheck && excludingRaid != Raid.Name.SERCA) count++
        if (sdVM.belgardinCheck && sdVM.belgardin.isGoldCheck && excludingRaid != Raid.Name.BELGARDIN) count++
        if (Raid.IS_EVENT_RAID_OPEN && eventVM.eventCheck && eventVM.event.isGoldCheck && excludingRaid != Raid.Name.EVENT_RAID) count++

        if (count < 2) {
            return true
        } else {
            if (!hasAlertShownInSession) {
                showGoldLimitAlert = true
                hasAlertShownInSession = true
            }
            return false
        }
    }

    var afterTradeableGold by mutableStateOf(0)
    var afterBoundGold by mutableStateOf(0)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private fun getCharacter(charName: String) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.getCharacterByName(charName).collect { character ->
                _character.value = character
            }
        }
        _isLoading.value = false
    }

    init {
        getCharacter(charName)
        viewModelScope.launch(Dispatchers.Main) {
            plusGold = _character.value?.plusGold ?: "0"
            minusGold = _character.value?.minusGold ?: "0"
            calcETCGold()
        }
    }

    fun onDelete() {
        viewModelScope.launch(Dispatchers.IO) {
            _character.value?.let {
                characterRepository.delete(_character.value!!)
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

    fun plusGoldValue(newValue: String) {
        plusGold = newValue.filter { it.isDigit() }
    }

    fun minusGoldValue(newValue: String) {
        minusGold = newValue.filter { it.isDigit() }
    }

    var etcGold by mutableStateOf(0)
    fun calcETCGold() {
        val plusGoldInt = plusGold.toIntOrNull() ?: 0
        val minusGoldInt = minusGold.toIntOrNull() ?: 0
        etcGold = plusGoldInt - minusGoldInt
    }

    var totalGold by mutableStateOf(0)
    private fun calcTotalGold(ad: Int, sd: Int, ev: Int) {
        calcETCGold()
        totalGold = ad + sd + ev + etcGold
    }

    fun updateTotalGold(ad: Int, sd: Int, ev: Int) {
        calcTotalGold(ad, sd, ev)
    }

    fun updateTotalGold(
        adTradeable: Int, adBound: Int,
        sdTradeable: Int, sdBound: Int,
        evTradeable: Int, evBound: Int
    ) {
        calcETCGold()
        afterTradeableGold = adTradeable + sdTradeable + evTradeable + etcGold
        afterBoundGold = adBound + sdBound + evBound
        totalGold = afterTradeableGold + afterBoundGold
    }

    var expanded by mutableStateOf(false)
    fun expand() {
        expanded = true
    }
    fun close() {
        expanded = false
    }

    val headerTitle = Raid.Name.RAID_LIST
    var selectedTab by mutableStateOf(0)
    fun moveHeader(index: Int) {
        selectedTab = index
    }

    private fun updateCharacterDetail(characterDetail: SearchedCharacterDetail, arkPassive: ArkPassive) {
        _character.value?.let {
            val newDetail = _character.value!!.copy(
                itemLevel = characterDetail.itemAvgLevel,
                combatPower = characterDetail.combatPower,
                guildName = characterDetail.guildName,
                title = characterDetail.title,
                characterLevel = characterDetail.characterLevel,
                expeditionLevel = characterDetail.expeditionLevel,
                pvpGradeName = "-",
                townLevel = characterDetail.townLevel,
                townName = characterDetail.townName,
                characterImage = characterDetail.characterImage,
            )
            characterRepository.update(newDetail)
        }
    }

    fun onReloadClick(characterName: String?, snackbarHostState: SnackbarHostState) {
        characterName?.let {
            viewModelScope.launch(Dispatchers.IO) {
                val characterDetail = getCharDetail(characterName)
                val arkPassive = getCharArkPassive(characterName)
                characterDetail?.let { characterDetails ->
                    arkPassive?.let { arkPassives ->
                        updateCharacterDetail(characterDetails, arkPassives)
                    }
                }
            }
            getCharacter(characterName)
        }
        doneSnackbar(
            snackbarHostState = snackbarHostState,
            text = SnackbarMessage.RELOAD
        )
    }

    private fun doneSnackbar(
        snackbarHostState: SnackbarHostState,
        text: String,
    ) {
        viewModelScope.launch {
            val job = launch {
                snackbarHostState.showSnackbar(message = text)
            }
            delay(2000L)
            job.cancel()
        }
    }

    fun onDoneClick(abyssDungeon: AbyssDungeonVM, shadowRaid: ShadowRaidVM ,eventRaid: EventRaidVM) {
        val originalCharacter = _character.value
        val originalCheckList = originalCharacter?.checkList
        val originalRaidInfo = originalCharacter?.raidPhaseInfo

        val update = originalCharacter?.let { original ->
            val updatedCheckList = originalCheckList?.copy(
                abyssDungeon = listOf(
                    originalCheckList.abyssDungeon[0].copy( // 지평의 성당
                        phases = listOf(
                            originalCheckList.abyssDungeon[0].phases[0].copy( // 1페
                                difficulty = abyssDungeon.cathedral.onePhase.level,
                                isClear =  if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.onePhase.clearCheck else false,
                                mCheck = if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.onePhase.seeMoreCheck else false,
                                isBoundSeeMore = abyssDungeon.cathedral.onePhase.isBoundSeeMore
                            ),
                            originalCheckList.abyssDungeon[0].phases[1].copy( // 2페
                                difficulty = abyssDungeon.cathedral.twoPhase.level,
                                isClear =  if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.twoPhase.clearCheck else false,
                                mCheck = if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.twoPhase.seeMoreCheck else false,
                                isBoundSeeMore = abyssDungeon.cathedral.twoPhase.isBoundSeeMore
                            ),
                        ),
                        isCheck = abyssDungeon.cathedralCheck,
                        isCompanionMode = abyssDungeon.cathedral.isCompanionMode,
                        isGoldCheck = abyssDungeon.cathedral.isGoldCheck
                    ),
                ),
                shadow = listOf(
                    originalCheckList.shadow[0].copy( // 세르카
                        phases = listOf(
                            originalCheckList.shadow[0].phases[0].copy(
                                // 1페
                                difficulty = shadowRaid.serca.onePhase.level,
                                isClear = if (shadowRaid.sercaCheck) shadowRaid.serca.onePhase.clearCheck else false,
                                mCheck = if (shadowRaid.sercaCheck) shadowRaid.serca.onePhase.seeMoreCheck else false,
                                isBoundSeeMore = shadowRaid.serca.onePhase.isBoundSeeMore
                            ),
                            originalCheckList.shadow[0].phases[1].copy(
                                // 2페
                                difficulty = shadowRaid.serca.twoPhase.level,
                                isClear = if (shadowRaid.sercaCheck) shadowRaid.serca.twoPhase.clearCheck else false,
                                mCheck = if (shadowRaid.sercaCheck) shadowRaid.serca.twoPhase.seeMoreCheck else false,
                                isBoundSeeMore = shadowRaid.serca.twoPhase.isBoundSeeMore
                            )
                        ),
                        isCheck = shadowRaid.sercaCheck,
                        isCompanionMode = shadowRaid.serca.isCompanionMode,
                        isGoldCheck = shadowRaid.serca.isGoldCheck
                    ),
                    originalCheckList.shadow[1].copy( // 벨가르딘
                        phases = listOf(
                            originalCheckList.shadow[1].phases[0].copy(
                                // 1페
                                difficulty = shadowRaid.belgardin.onePhase.level,
                                isClear = if (shadowRaid.belgardinCheck) shadowRaid.belgardin.onePhase.clearCheck else false,
                                mCheck = if (shadowRaid.belgardinCheck) shadowRaid.belgardin.onePhase.seeMoreCheck else false,
                                isBoundSeeMore = shadowRaid.belgardin.onePhase.isBoundSeeMore
                            ),
                            originalCheckList.shadow[1].phases[1].copy(
                                // 2페
                                difficulty = shadowRaid.belgardin.twoPhase.level,
                                isClear = if (shadowRaid.belgardinCheck) shadowRaid.belgardin.twoPhase.clearCheck else false,
                                mCheck = if (shadowRaid.belgardinCheck) shadowRaid.belgardin.twoPhase.seeMoreCheck else false,
                                isBoundSeeMore = shadowRaid.belgardin.twoPhase.isBoundSeeMore
                            )
                        ),
                        isCheck = shadowRaid.belgardinCheck,
                        isCompanionMode = shadowRaid.belgardin.isCompanionMode,
                        isGoldCheck = shadowRaid.belgardin.isGoldCheck
                    )
                ),
                event = listOf(
                    originalCheckList.event[0].copy( // 이벤트 레이드
                        phases = listOf(
                            originalCheckList.event[0].phases[0].copy(
                                // 1페
                                difficulty = eventRaid.event.onePhase.level,
                                isClear = if (eventRaid.eventCheck) eventRaid.event.onePhase.clearCheck else false,
                                mCheck = if (eventRaid.eventCheck) eventRaid.event.onePhase.seeMoreCheck else false,
                                isBoundSeeMore = eventRaid.event.onePhase.isBoundSeeMore
                            )
                        ),
                        isCheck = eventRaid.eventCheck,
                        isCompanionMode = eventRaid.event.isCompanionMode,
                        isGoldCheck = eventRaid.event.isGoldCheck
                    )
                )
            )

            val updatedRaidInfo = originalRaidInfo?.copy(
                eventPhase = if (!eventRaid.eventCheck) 0 else originalRaidInfo.eventPhase,
                eventTotalGold = if (!eventRaid.eventCheck) 0 else originalRaidInfo.eventTotalGold,
                cathedralPhase = if (!abyssDungeon.cathedralCheck) 0 else originalRaidInfo.cathedralPhase,
                cathedralTotalGold = if (!abyssDungeon.cathedralCheck) 0 else originalRaidInfo.cathedralTotalGold,
                belgardinPhase = if (!shadowRaid.belgardinCheck) 0 else originalRaidInfo.belgardinPhase,
                belgardinTotalGold = if (!shadowRaid.belgardinCheck) 0 else originalRaidInfo.belgardinTotalGold,
                sercaPhase = if (!shadowRaid.sercaCheck) 0 else originalRaidInfo.sercaPhase,
                sercaTotalGold = if (!shadowRaid.sercaCheck) 0 else originalRaidInfo.sercaTotalGold,
            )

            val cathedralT = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) abyssDungeon.cathedral.tradeableGold else 0
            val cathedralB = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) abyssDungeon.cathedral.boundGold else 0
            val sercaT = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) shadowRaid.serca.tradeableGold else 0
            val sercaB = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) shadowRaid.serca.boundGold else 0
            val belgardinT = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) shadowRaid.belgardin.tradeableGold else 0
            val belgardinB = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) shadowRaid.belgardin.boundGold else 0
            val eventT = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck) eventRaid.event.tradeableGold else 0
            val eventB = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck) eventRaid.event.boundGold else 0

            // 주간 목표 골드 (유통 / 귀속 분리)
            val weeklyTradeable = cathedralT + sercaT + belgardinT + eventT
            val weeklyBound = cathedralB + sercaB + belgardinB + eventB

//            // 현재 클리어한 관문 기준 획득 골드 재계산
//            val earnedCathedralT = when (updatedRaidInfo?.cathedralPhase) {
//                1 -> abyssDungeon.cathedral.onePhase.tradeableGold
//                2 -> abyssDungeon.cathedral.tradeableGold
//                else -> 0
//            }
//            val earnedCathedralB = when (updatedRaidInfo?.cathedralPhase) {
//                1 -> abyssDungeon.cathedral.onePhase.boundGold
//                2 -> abyssDungeon.cathedral.boundGold
//                else -> 0
//            }
//            val earnedSercaT = when (updatedRaidInfo?.sercaPhase) {
//                1 -> shadowRaid.serca.onePhase.tradeableGold
//                2 -> shadowRaid.serca.tradeableGold
//                else -> 0
//            }
//            val earnedSercaB = when (updatedRaidInfo?.sercaPhase) {
//                1 -> shadowRaid.serca.onePhase.boundGold
//                2 -> shadowRaid.serca.boundGold
//                else -> 0
//            }
//            val earnedBelgardinT = when (updatedRaidInfo?.belgardinPhase) {
//                1 -> shadowRaid.belgardin.onePhase.tradeableGold
//                2 -> shadowRaid.belgardin.tradeableGold
//                else -> 0
//            }
//            val earnedBelgardinB = when (updatedRaidInfo?.belgardinPhase) {
//                1 -> shadowRaid.belgardin.onePhase.boundGold
//                2 -> shadowRaid.belgardin.boundGold
//                else -> 0
//            }
//            val earnedEventT = if (updatedRaidInfo?.eventPhase == 1) eventRaid.event.onePhase.tradeableGold else 0
//            val earnedEventB = if (updatedRaidInfo?.eventPhase == 1) eventRaid.event.onePhase.boundGold else 0

            // 현재 클리어한 관문 기준 획득 골드 재계산 (isGoldCheck가 true일 때만 합산)
            val earnedCathedralT = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) {
                when (updatedRaidInfo?.cathedralPhase) {
                    1 -> abyssDungeon.cathedral.onePhase.tradeableGold
                    2 -> abyssDungeon.cathedral.tradeableGold
                    else -> 0
                }
            } else 0
            val earnedCathedralB = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) {
                when (updatedRaidInfo?.cathedralPhase) {
                    1 -> abyssDungeon.cathedral.onePhase.boundGold
                    2 -> abyssDungeon.cathedral.boundGold
                    else -> 0
                }
            } else 0

            val earnedSercaT = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) {
                when (updatedRaidInfo?.sercaPhase) {
                    1 -> shadowRaid.serca.onePhase.tradeableGold
                    2 -> shadowRaid.serca.tradeableGold
                    else -> 0
                }
            } else 0
            val earnedSercaB = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) {
                when (updatedRaidInfo?.sercaPhase) {
                    1 -> shadowRaid.serca.onePhase.boundGold
                    2 -> shadowRaid.serca.boundGold
                    else -> 0
                }
            } else 0

            val earnedBelgardinT = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) {
                when (updatedRaidInfo?.belgardinPhase) {
                    1 -> shadowRaid.belgardin.onePhase.tradeableGold
                    2 -> shadowRaid.belgardin.tradeableGold
                    else -> 0
                }
            } else 0
            val earnedBelgardinB = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) {
                when (updatedRaidInfo?.belgardinPhase) {
                    1 -> shadowRaid.belgardin.onePhase.boundGold
                    2 -> shadowRaid.belgardin.boundGold
                    else -> 0
                }
            } else 0

            val earnedEventT = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck && updatedRaidInfo?.eventPhase == 1) {
                eventRaid.event.onePhase.tradeableGold
            } else 0
            val earnedEventB = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck && updatedRaidInfo?.eventPhase == 1) {
                eventRaid.event.onePhase.boundGold
            } else 0

            original.copy(
                weeklyGold = weeklyTradeable,
                boundWeeklyGold = weeklyBound,
                plusGold = plusGold.ifEmpty { "0" },
                minusGold = minusGold.ifEmpty { "0" },
                earnGold = earnedCathedralT + earnedSercaT + earnedBelgardinT + earnedEventT,
                boundEarnGold = earnedCathedralB + earnedSercaB + earnedBelgardinB + earnedEventB,
                checkList = updatedCheckList ?: original.checkList,
                raidPhaseInfo = updatedRaidInfo ?: original.raidPhaseInfo
            )
        }

        update?.let {
            viewModelScope.launch(Dispatchers.IO) {
                characterRepository.update(update)
            }
        }
    }
}