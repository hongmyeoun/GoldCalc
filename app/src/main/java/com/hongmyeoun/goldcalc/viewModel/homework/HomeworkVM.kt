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
            if (!character.characterImage.isNullOrEmpty()) {
                viewModelScope.launch(Dispatchers.IO) {
                    val newValue = !character.avatarImage
                    val avatarImgUpdate = _character.value!!.copy(avatarImage = newValue)
                    characterRepository.update(avatarImgUpdate)
                }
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
    private fun calcTotalGold(cb: Int, ad: Int, kz: Int, ep: Int, sd: Int, ev: Int) {
        calcETCGold()
        totalGold = cb + ad + kz + ep + sd + ev + etcGold
    }

    fun updateTotalGold(cb: Int, ad: Int, kz: Int, ep: Int, sd: Int, ev: Int) {
        calcTotalGold(cb, ad, kz, ep, sd, ev)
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
                evolutionLevel = arkPassive.stats?.getOrNull(0)?.point ?: 0,
                enlightenmentLevel = arkPassive.stats?.getOrNull(1)?.point ?: 0,
                leapLevel = arkPassive.stats?.getOrNull(2)?.point ?: 0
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

    fun onDoneClick(commandRaid: CommandBossVM, abyssDungeon: AbyssDungeonVM, kazerothRaid: KazerothRaidVM, epicRaid: EpicRaidVM, shadowRaid: ShadowRaidVM ,eventRaid: EventRaidVM) {
        val originalCharacter = _character.value
        val originalCheckList = originalCharacter?.checkList
        val originalRaidInfo = originalCharacter?.raidPhaseInfo

        val update = originalCharacter?.let { original ->
            val updatedCheckList = originalCheckList?.copy(
                command = listOf(
                    originalCheckList.command[0].copy(
                        // 발탄
                        phases = listOf(
                            originalCheckList.command[0].phases[0].copy(
                                // 1페
                                difficulty = commandRaid.valtan.onePhase.level,
                                isClear =  if (commandRaid.valtanCheck) commandRaid.valtan.onePhase.clearCheck else false,
                                mCheck = if (commandRaid.valtanCheck) commandRaid.valtan.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[0].phases[1].copy(
                                // 2페
                                difficulty = commandRaid.valtan.twoPhase.level,
                                isClear =  if (commandRaid.valtanCheck) commandRaid.valtan.twoPhase.clearCheck else false,
                                mCheck = if (commandRaid.valtanCheck) commandRaid.valtan.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = commandRaid.valtanCheck,
                    ),
                    originalCheckList.command[1].copy(
                        // 비아키스
                        phases = listOf(
                            originalCheckList.command[1].phases[0].copy(
                                // 1페
                                difficulty = commandRaid.biackiss.onePhase.level,
                                isClear =  if (commandRaid.biaCheck) commandRaid.biackiss.onePhase.clearCheck else false,
                                mCheck = if (commandRaid.biaCheck) commandRaid.biackiss.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[1].phases[1].copy(
                                // 2페
                                difficulty = commandRaid.biackiss.twoPhase.level,
                                isClear =  if (commandRaid.biaCheck) commandRaid.biackiss.twoPhase.clearCheck else false,
                                mCheck = if (commandRaid.biaCheck) commandRaid.biackiss.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = commandRaid.biaCheck,
                    ),
                    originalCheckList.command[2].copy(
                        // 쿠크세이튼
                        phases = listOf(
                            originalCheckList.command[2].phases[0].copy(
                                // 1페
                                difficulty = commandRaid.koukuSaton.onePhase.level,
                                isClear =  if (commandRaid.koukuCheck) commandRaid.koukuSaton.onePhase.clearCheck else false,
                                mCheck = if (commandRaid.koukuCheck) commandRaid.koukuSaton.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[2].phases[1].copy(
                                // 2페
                                difficulty = commandRaid.koukuSaton.twoPhase.level,
                                isClear =  if (commandRaid.koukuCheck) commandRaid.koukuSaton.twoPhase.clearCheck else false,
                                mCheck = if (commandRaid.koukuCheck) commandRaid.koukuSaton.twoPhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[2].phases[2].copy( // 3페
                                difficulty = commandRaid.koukuSaton.threePhase.level,
                                isClear =  if (commandRaid.koukuCheck) commandRaid.koukuSaton.threePhase.clearCheck else false,
                                mCheck = if (commandRaid.koukuCheck) commandRaid.koukuSaton.threePhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = commandRaid.koukuCheck,
                    ),
                    originalCheckList.command[3].copy(
                        // 아브렐슈드
                        phases = listOf(
                            originalCheckList.command[3].phases[0].copy(
                                // 1페
                                difficulty = commandRaid.abrelshud.onePhase.level,
                                isClear =  if (commandRaid.abreCheck) commandRaid.abrelshud.onePhase.clearCheck else false,
                                mCheck = if (commandRaid.abreCheck) commandRaid.abrelshud.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[3].phases[1].copy(
                                // 2페
                                difficulty = commandRaid.abrelshud.twoPhase.level,
                                isClear =  if (commandRaid.abreCheck) commandRaid.abrelshud.twoPhase.clearCheck else false,
                                mCheck = if (commandRaid.abreCheck) commandRaid.abrelshud.twoPhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[3].phases[2].copy( // 3페
                                difficulty = commandRaid.abrelshud.threePhase.level,
                                isClear =  if (commandRaid.abreCheck) commandRaid.abrelshud.threePhase.clearCheck else false,
                                mCheck = if (commandRaid.abreCheck) commandRaid.abrelshud.threePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[3].phases[3].copy( // 4페
                                difficulty = commandRaid.abrelshud.fourPhase.level,
                                isClear =  if (commandRaid.abreCheck) commandRaid.abrelshud.fourPhase.clearCheck else false,
                                mCheck = if (commandRaid.abreCheck) commandRaid.abrelshud.fourPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = commandRaid.abreCheck,
                    ),
                    originalCheckList.command[4].copy(
                        // 일리아칸
                        phases = listOf(
                            originalCheckList.command[4].phases[0].copy(
                                // 1페
                                difficulty = commandRaid.illiakan.onePhase.level,
                                isClear =  if (commandRaid.illiCheck) commandRaid.illiakan.onePhase.clearCheck else false,
                                mCheck = if (commandRaid.illiCheck) commandRaid.illiakan.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[4].phases[1].copy(
                                // 2페
                                difficulty = commandRaid.illiakan.twoPhase.level,
                                isClear =  if (commandRaid.illiCheck) commandRaid.illiakan.twoPhase.clearCheck else false,
                                mCheck = if (commandRaid.illiCheck) commandRaid.illiakan.twoPhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[4].phases[2].copy( // 3페
                                difficulty = commandRaid.illiakan.threePhase.level,
                                isClear =  if (commandRaid.illiCheck) commandRaid.illiakan.threePhase.clearCheck else false,
                                mCheck = if (commandRaid.illiCheck) commandRaid.illiakan.threePhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = commandRaid.illiCheck,
                    ),
                    originalCheckList.command[5].copy(
                        // 카멘
                        phases = listOf(
                            originalCheckList.command[5].phases[0].copy(
                                // 1페
                                difficulty = commandRaid.kamen.onePhase.level,
                                isClear =  if (commandRaid.kamenCheck) commandRaid.kamen.onePhase.clearCheck else false,
                                mCheck = if (commandRaid.kamenCheck) commandRaid.kamen.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[5].phases[1].copy(
                                // 2페
                                difficulty = commandRaid.kamen.twoPhase.level,
                                isClear =  if (commandRaid.kamenCheck) commandRaid.kamen.twoPhase.clearCheck else false,
                                mCheck = if (commandRaid.kamenCheck) commandRaid.kamen.twoPhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[5].phases[2].copy( // 3페
                                difficulty = commandRaid.kamen.threePhase.level,
                                isClear =  if (commandRaid.kamenCheck) commandRaid.kamen.threePhase.clearCheck else false,
                                mCheck = if (commandRaid.kamenCheck) commandRaid.kamen.threePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.command[5].phases[3].copy( // 4페
                                difficulty = commandRaid.kamen.fourPhase.level,
                                isClear =  if (commandRaid.kamenCheck) commandRaid.kamen.fourPhase.clearCheck else false,
                                mCheck = if (commandRaid.kamenCheck) commandRaid.kamen.fourPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = commandRaid.kamenCheck,
                    ),
                ),
                abyssDungeon = listOf(
                    originalCheckList.abyssDungeon[0].copy( // 카양겔
                        phases = listOf(
                            originalCheckList.abyssDungeon[0].phases[0].copy( // 1페
                                difficulty = abyssDungeon.kayangel.onePhase.level,
                                isClear =  if (abyssDungeon.kayangelCheck) abyssDungeon.kayangel.onePhase.clearCheck else false,
                                mCheck = if (abyssDungeon.kayangelCheck) abyssDungeon.kayangel.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.abyssDungeon[0].phases[1].copy( // 2페
                                difficulty = abyssDungeon.kayangel.twoPhase.level,
                                isClear =  if (abyssDungeon.kayangelCheck) abyssDungeon.kayangel.twoPhase.clearCheck else false,
                                mCheck = if (abyssDungeon.kayangelCheck) abyssDungeon.kayangel.twoPhase.seeMoreCheck else false,
                            ),
                            originalCheckList.abyssDungeon[0].phases[2].copy( // 3페
                                difficulty = abyssDungeon.kayangel.threePhase.level,
                                isClear =  if (abyssDungeon.kayangelCheck) abyssDungeon.kayangel.threePhase.clearCheck else false,
                                mCheck = if (abyssDungeon.kayangelCheck) abyssDungeon.kayangel.threePhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = abyssDungeon.kayangelCheck
                    ),
                    originalCheckList.abyssDungeon[1].copy( // 상아탑
                        phases = listOf(
                            originalCheckList.abyssDungeon[1].phases[0].copy( // 1페
                                difficulty = abyssDungeon.ivoryTower.onePhase.level,
                                isClear =  if (abyssDungeon.ivoryCheck) abyssDungeon.ivoryTower.onePhase.clearCheck else false,
                                mCheck = if (abyssDungeon.ivoryCheck) abyssDungeon.ivoryTower.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.abyssDungeon[1].phases[1].copy( // 2페
                                difficulty = abyssDungeon.ivoryTower.twoPhase.level,
                                isClear =  if (abyssDungeon.ivoryCheck) abyssDungeon.ivoryTower.twoPhase.clearCheck else false,
                                mCheck = if (abyssDungeon.ivoryCheck) abyssDungeon.ivoryTower.twoPhase.seeMoreCheck else false,
                            ),
                            originalCheckList.abyssDungeon[1].phases[2].copy( // 3페
                                difficulty = abyssDungeon.ivoryTower.threePhase.level,
                                isClear =  if (abyssDungeon.ivoryCheck) abyssDungeon.ivoryTower.threePhase.clearCheck else false,
                                mCheck = if (abyssDungeon.ivoryCheck) abyssDungeon.ivoryTower.threePhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = abyssDungeon.ivoryCheck
                    ),
                    originalCheckList.abyssDungeon[2].copy( // 지평의 성당
                        phases = listOf(
                            originalCheckList.abyssDungeon[2].phases[0].copy( // 1페
                                difficulty = abyssDungeon.cathedral.onePhase.level,
                                isClear =  if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.onePhase.clearCheck else false,
                                mCheck = if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.abyssDungeon[2].phases[1].copy( // 2페
                                difficulty = abyssDungeon.cathedral.twoPhase.level,
                                isClear =  if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.twoPhase.clearCheck else false,
                                mCheck = if (abyssDungeon.cathedralCheck) abyssDungeon.cathedral.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = abyssDungeon.cathedralCheck
                    ),
                ),
                kazeroth = listOf(
                    originalCheckList.kazeroth[0].copy( // 에키드나
                        phases = listOf(
                            originalCheckList.kazeroth[0].phases[0].copy(
                                // 1페
                                difficulty = kazerothRaid.echidna.onePhase.level,
                                isClear =  if (kazerothRaid.echiCheck) kazerothRaid.echidna.onePhase.clearCheck else false,
                                mCheck = if (kazerothRaid.echiCheck) kazerothRaid.echidna.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.kazeroth[0].phases[1].copy(
                                // 2페
                                difficulty = kazerothRaid.echidna.twoPhase.level,
                                isClear =  if (kazerothRaid.echiCheck) kazerothRaid.echidna.twoPhase.clearCheck else false,
                                mCheck = if (kazerothRaid.echiCheck) kazerothRaid.echidna.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = kazerothRaid.echiCheck
                    ),
                    originalCheckList.kazeroth[1].copy( // 에기르
                        phases = listOf(
                            originalCheckList.kazeroth[1].phases[0].copy(
                                // 1페
                                difficulty = kazerothRaid.egir.onePhase.level,
                                isClear =  if (kazerothRaid.egirCheck) kazerothRaid.egir.onePhase.clearCheck else false,
                                mCheck = if (kazerothRaid.egirCheck) kazerothRaid.egir.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.kazeroth[1].phases[1].copy(
                                // 2페
                                difficulty = kazerothRaid.egir.twoPhase.level,
                                isClear =  if (kazerothRaid.egirCheck) kazerothRaid.egir.twoPhase.clearCheck else false,
                                mCheck = if (kazerothRaid.egirCheck) kazerothRaid.egir.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = kazerothRaid.egirCheck
                    ),
                    originalCheckList.kazeroth[2].copy( // 아브렐슈드2
                        phases = listOf(
                            originalCheckList.kazeroth[2].phases[0].copy(
                                // 1페
                                difficulty = kazerothRaid.abrelshud2.onePhase.level,
                                isClear =  if (kazerothRaid.abrelCheck) kazerothRaid.abrelshud2.onePhase.clearCheck else false,
                                mCheck = if (kazerothRaid.abrelCheck) kazerothRaid.abrelshud2.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.kazeroth[2].phases[1].copy(
                                // 2페
                                difficulty = kazerothRaid.abrelshud2.twoPhase.level,
                                isClear =  if (kazerothRaid.abrelCheck) kazerothRaid.abrelshud2.twoPhase.clearCheck else false,
                                mCheck = if (kazerothRaid.abrelCheck) kazerothRaid.abrelshud2.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = kazerothRaid.abrelCheck
                    ),
                    originalCheckList.kazeroth[3].copy( // 3막 : 칠흑, 폭풍의 밤
                        phases = listOf(
                            originalCheckList.kazeroth[3].phases[0].copy(
                                // 1페
                                difficulty = kazerothRaid.mordum.onePhase.level,
                                isClear =  if (kazerothRaid.mordumCheck) kazerothRaid.mordum.onePhase.clearCheck else false,
                                mCheck = if (kazerothRaid.mordumCheck) kazerothRaid.mordum.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.kazeroth[3].phases[1].copy(
                                // 2페
                                difficulty = kazerothRaid.mordum.twoPhase.level,
                                isClear =  if (kazerothRaid.mordumCheck) kazerothRaid.mordum.twoPhase.clearCheck else false,
                                mCheck = if (kazerothRaid.mordumCheck) kazerothRaid.mordum.twoPhase.seeMoreCheck else false,
                            ),
                            originalCheckList.kazeroth[3].phases[2].copy(
                                // 2페
                                difficulty = kazerothRaid.mordum.threePhase.level,
                                isClear =  if (kazerothRaid.mordumCheck) kazerothRaid.mordum.threePhase.clearCheck else false,
                                mCheck = if (kazerothRaid.mordumCheck) kazerothRaid.mordum.threePhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = kazerothRaid.mordumCheck
                    ),
                    originalCheckList.kazeroth[4].copy( // 4막 폭풍의 성체
                        phases = listOf(
                            originalCheckList.kazeroth[4].phases[0].copy(
                                // 1페
                                difficulty = kazerothRaid.armoche.onePhase.level,
                                isClear =  if (kazerothRaid.armocheCheck) kazerothRaid.armoche.onePhase.clearCheck else false,
                                mCheck = if (kazerothRaid.armocheCheck) kazerothRaid.armoche.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.kazeroth[4].phases[1].copy(
                                // 2페
                                difficulty = kazerothRaid.armoche.twoPhase.level,
                                isClear =  if (kazerothRaid.armocheCheck) kazerothRaid.armoche.twoPhase.clearCheck else false,
                                mCheck = if (kazerothRaid.armocheCheck) kazerothRaid.armoche.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = kazerothRaid.armocheCheck
                    ),
                    originalCheckList.kazeroth[5].copy( // 종막 최후의 날
                        phases = listOf(
                            originalCheckList.kazeroth[5].phases[0].copy(
                                // 1페
                                difficulty = kazerothRaid.kazeroth.onePhase.level,
                                isClear =  if (kazerothRaid.kazerothCheck) kazerothRaid.kazeroth.onePhase.clearCheck else false,
                                mCheck = if (kazerothRaid.kazerothCheck) kazerothRaid.kazeroth.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.kazeroth[5].phases[1].copy(
                                // 2페
                                difficulty = kazerothRaid.kazeroth.twoPhase.level,
                                isClear =  if (kazerothRaid.kazerothCheck) kazerothRaid.kazeroth.twoPhase.clearCheck else false,
                                mCheck = if (kazerothRaid.kazerothCheck) kazerothRaid.kazeroth.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = kazerothRaid.kazerothCheck
                    ),
                ),
                shadow = listOf(
                    originalCheckList.shadow[0].copy( // 세르카
                        phases = listOf(
                            originalCheckList.shadow[0].phases[0].copy(
                                // 1페
                                difficulty = shadowRaid.serca.onePhase.level,
                                isClear = if (shadowRaid.sercaCheck) shadowRaid.serca.onePhase.clearCheck else false,
                                mCheck = if (shadowRaid.sercaCheck) shadowRaid.serca.onePhase.seeMoreCheck else false
                            ),
                            originalCheckList.shadow[0].phases[1].copy(
                                // 2페
                                difficulty = shadowRaid.serca.twoPhase.level,
                                isClear = if (shadowRaid.sercaCheck) shadowRaid.serca.twoPhase.clearCheck else false,
                                mCheck = if (shadowRaid.sercaCheck) shadowRaid.serca.twoPhase.seeMoreCheck else false
                            )
                        ),
                        isCheck = shadowRaid.sercaCheck
                    ),
                    originalCheckList.shadow[1].copy( // 벨가르딘
                        phases = listOf(
                            originalCheckList.shadow[1].phases[0].copy(
                                // 1페
                                difficulty = shadowRaid.belgardin.onePhase.level,
                                isClear = if (shadowRaid.sercaCheck) shadowRaid.belgardin.onePhase.clearCheck else false,
                                mCheck = if (shadowRaid.sercaCheck) shadowRaid.belgardin.onePhase.seeMoreCheck else false
                            ),
                            originalCheckList.shadow[0].phases[1].copy(
                                // 2페
                                difficulty = shadowRaid.belgardin.twoPhase.level,
                                isClear = if (shadowRaid.belgardinCheck) shadowRaid.belgardin.twoPhase.clearCheck else false,
                                mCheck = if (shadowRaid.belgardinCheck) shadowRaid.belgardin.twoPhase.seeMoreCheck else false
                            )
                        ),
                        isCheck = shadowRaid.belgardinCheck
                    )
                ),
                epic = listOf(
                    originalCheckList.epic[0].copy( // 베히모스
                        phases = listOf(
                            originalCheckList.epic[0].phases[0].copy(
                                // 1페
                                difficulty = epicRaid.behemoth.onePhase.level,
                                isClear =  if (epicRaid.beheCheck) epicRaid.behemoth.onePhase.clearCheck else false,
                                mCheck = if (epicRaid.beheCheck) epicRaid.behemoth.onePhase.seeMoreCheck else false,
                            ),
                            originalCheckList.epic[0].phases[1].copy(
                                // 2페
                                difficulty = epicRaid.behemoth.twoPhase.level,
                                isClear =  if (epicRaid.beheCheck) epicRaid.behemoth.twoPhase.clearCheck else false,
                                mCheck = if (epicRaid.beheCheck) epicRaid.behemoth.twoPhase.seeMoreCheck else false,
                            ),
                        ),
                        isCheck = epicRaid.beheCheck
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
                            )
                        ),
                        isCheck = eventRaid.eventCheck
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
                kazerothPhase = if (!kazerothRaid.kazerothCheck) 0 else originalRaidInfo.kazerothPhase,
                kazerothTotalGold = if (!kazerothRaid.kazerothCheck) 0 else originalRaidInfo.kazerothTotalGold,
                armochePhase = if (!kazerothRaid.armocheCheck) 0 else originalRaidInfo.armochePhase,
                armocheTotalGold = if (!kazerothRaid.armocheCheck) 0 else originalRaidInfo.armocheTotalGold,
                mordumPhase = if (!kazerothRaid.mordumCheck) 0 else originalRaidInfo.mordumPhase,
                mordumTotalGold = if (!kazerothRaid.mordumCheck) 0 else originalRaidInfo.mordumTotalGold,
                abrel2Phase = if (!kazerothRaid.abrelCheck) 0 else originalRaidInfo.abrel2Phase,
                abrel2TotalGold = if (!kazerothRaid.abrelCheck) 0 else originalRaidInfo.abrel2TotalGold,
                egirPhase = if (!kazerothRaid.egirCheck) 0 else originalRaidInfo.egirPhase,
                egirTotalGold = if (!kazerothRaid.egirCheck) 0 else originalRaidInfo.egirTotalGold,
                behemothPhase = if (!epicRaid.beheCheck) 0 else originalRaidInfo.behemothPhase,
                behemothTotalGold = if (!epicRaid.beheCheck) 0 else originalRaidInfo.behemothTotalGold,
                echidnaPhase = if (!kazerothRaid.echiCheck) 0 else originalRaidInfo.echidnaPhase,
                echidnaTotalGold = if (!kazerothRaid.echiCheck) 0 else originalRaidInfo.echidnaTotalGold,
                kamenPhase = if (!commandRaid.kamenCheck) 0 else originalRaidInfo.kamenPhase,
                kamenTotalGold = if (!commandRaid.kamenCheck) 0 else originalRaidInfo.kamenTotalGold,
                ivoryPhase = if (!abyssDungeon.ivoryCheck) 0 else originalRaidInfo.ivoryPhase,
                ivoryTotalGold = if (!abyssDungeon.ivoryCheck) 0 else originalRaidInfo.ivoryTotalGold,
                illiakanPhase = if (!commandRaid.illiCheck) 0 else originalRaidInfo.illiakanPhase,
                illiakanTotalGold = if (!commandRaid.illiCheck) 0 else originalRaidInfo.illiakanTotalGold,
                kayangelPhase = if (!abyssDungeon.kayangelCheck) 0 else originalRaidInfo.kayangelPhase,
                kayangelTotalGold = if (!abyssDungeon.kayangelCheck) 0 else originalRaidInfo.kayangelTotalGold,
                abrelPhase = if (!commandRaid.abreCheck) 0 else originalRaidInfo.abrelPhase,
                abrelTotalGold = if (!commandRaid.abreCheck) 0 else originalRaidInfo.abrelTotalGold,
                koukuPhase = if (!commandRaid.koukuCheck) 0 else originalRaidInfo.koukuPhase,
                koukuTotalGold = if (!commandRaid.koukuCheck) 0 else originalRaidInfo.koukuTotalGold,
                biackissPhase = if (!commandRaid.biaCheck) 0 else originalRaidInfo.biackissPhase,
                biackissTotalGold = if (!commandRaid.biaCheck) 0 else originalRaidInfo.biackissTotalGold,
                valtanPhase = if (!commandRaid.valtanCheck) 0 else originalRaidInfo.valtanPhase,
                valtanTotalGold = if (!commandRaid.valtanCheck) 0 else originalRaidInfo.valtanTotalGold,
            )

            var updateEarnGold = original.earnGold
            updatedRaidInfo?.let {
                updateEarnGold = updatedRaidInfo.eventTotalGold + updatedRaidInfo.cathedralTotalGold + updatedRaidInfo.belgardinTotalGold + updatedRaidInfo.sercaTotalGold + updatedRaidInfo.kazerothTotalGold + updatedRaidInfo.armocheTotalGold + updatedRaidInfo.mordumTotalGold + updatedRaidInfo.abrel2TotalGold + updatedRaidInfo.egirTotalGold + updatedRaidInfo.behemothTotalGold + updatedRaidInfo.echidnaTotalGold + updatedRaidInfo.kamenTotalGold + updatedRaidInfo.ivoryTotalGold + updatedRaidInfo.illiakanTotalGold + updatedRaidInfo.kayangelTotalGold + updatedRaidInfo.abrelTotalGold + updatedRaidInfo.koukuTotalGold + updatedRaidInfo.biackissTotalGold + updatedRaidInfo.valtanTotalGold
            }

            original.copy(
                weeklyGold = totalGold,
                plusGold = plusGold.ifEmpty { "0" },
                minusGold = minusGold.ifEmpty { "0" },
                earnGold = updateEarnGold,
                checkList = updatedCheckList?: original.checkList,
                raidPhaseInfo = updatedRaidInfo?: original.raidPhaseInfo
            )
        }

        update?.let {
            viewModelScope.launch(Dispatchers.IO) {
                characterRepository.update(update)
            }
        }
    }
}