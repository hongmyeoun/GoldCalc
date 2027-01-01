package com.hongmyeoun.goldcalc.viewModel.homework

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.constants.viewConst.SnackbarMessage
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.homework.WeeklyEtcRewards
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharArkPassive
import com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.getCharDetail
import com.hongmyeoun.goldcalc.model.lostArkApi.SearchedCharacterDetail
import com.hongmyeoun.goldcalc.model.profile.arkpassive.ArkPassive
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.model.roomDB.character.CheckList
import com.hongmyeoun.goldcalc.model.roomDB.character.EtcSetting
import com.hongmyeoun.goldcalc.model.roomDB.character.RaidPhaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.ceil

class HomeworkVM @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val marketPriceStorage: MarketPriceStorage,
    charName: String
) : ViewModel() {
    private val _character = MutableStateFlow<Character?>(null)
    val character: StateFlow<Character?> = _character

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog
    fun onDismissRequest() { _showDialog.value = false }
    fun onClicked() { _showDialog.value = true }

    private val _showDetail = MutableStateFlow(false)
    val showDetail: StateFlow<Boolean> = _showDetail
    fun onShowDetailClicked() { _showDetail.value = !_showDetail.value }

    // 직접 입력 골드 상태
    var plusGold by mutableStateOf("0")
    var minusGold by mutableStateOf("0")
    var boundPlusGold by mutableStateOf("0")
    var boundMinusGold by mutableStateOf("0")

    // 시세 및 영지 효과 상태 (MarketPriceStorage 연동)
    var marketPrices by mutableStateOf(marketPriceStorage.loadPrices())
        private set
    var priceUpdatedAt by mutableStateOf(marketPriceStorage.getUpdatedAt())
        private set
    var feeReduction by mutableStateOf(marketPriceStorage.getFeeReduction())
        private set
    var greatSuccess by mutableStateOf(marketPriceStorage.getGreatSuccess())
        private set
    var isRefreshingPrices by mutableStateOf(false)
        private set

    // ETC 계산기 입력 상태
    var guardianStage by mutableStateOf(0)
        private set
    var adventureDays by mutableStateOf(0)
        private set
    var lifeDays by mutableStateOf(0)
        private set
    var customEnergyStr by mutableStateOf("")
        private set
    var salesMode by mutableStateOf("직접")
        private set
    var selectedRecipeName by mutableStateOf<String?>(null)
        private set
    var worldBossTier by mutableStateOf(1)
        private set
    var isWorldBossChecked by mutableStateOf(false)
        private set

    // 시세 단가 및 경과 시간 파생 상태
    val gemPrice: Int
        get() = marketPrices["1레벨 광휘의 보석"]?.price ?: 0

    val rawStonePrice: Int
        get() = marketPrices["생명의 결정"]?.price ?: 0

    val stoneBundleCount: Int
        get() = marketPrices["생명의 결정"]?.bundleCount ?: 100

    val priceElapsedText: String
        get() {
            if (priceUpdatedAt == 0L) return "시세 정보 없음"
            val diffSec = (System.currentTimeMillis() - priceUpdatedAt) / 1000
            return when {
                diffSec < 60 -> "방금 전 시세"
                diffSec < 3600 -> "${diffSec / 60}분 전 시세"
                diffSec < 86400 -> "${diffSec / 3600}시간 전 시세"
                else -> "${diffSec / 86400}일 전 시세"
            }
        }

    // 원정대 공통 수익 (모험의 섬 + 월드보스 + 생활)
    val expeditionSharedGold: Int
        get() = adventureGold + worldBossGold + maxOf(0, lifeGold)

    // 현재 캐릭터 최종 반영 골드 = 캐릭터 개별(가디언 프론티어) + 원정대 공통 수익
    val totalCalculatedTradeable: Int
        get() = if (isMainExpeditionCharacter) {
            guardianGold + expeditionSharedGold
        } else {
            guardianGold
        }

    val expeditionOwnerCharName: String
        get() = marketPriceStorage.loadExpeditionEtcSetting().ownerCharName



    // 영지 제작 이익률 및 선택된 레시피 파생 상태
    val profitResults by derivedStateOf {
        WeeklyEtcRewards.calculateProfits(marketPrices, feeReduction, greatSuccess)
    }

    val selectedRecipeResult by derivedStateOf {
        profitResults.find { it.recipe.name == selectedRecipeName }
    }

    // 각 콘텐츠별 보상 및 골드 계산 프로퍼티
    val guardianGems: Int
        get() = WeeklyEtcRewards.GUARDIAN_FRONTIER_GEMS.getOrElse(guardianStage) { 0 }

    val guardianGold: Int
        get() = guardianGems * gemPrice

    val adventureGems: Int
        get() = adventureDays * WeeklyEtcRewards.ADVENTURE_ISLAND_GEMS_PER_DAY

    val adventureGold: Int
        get() = adventureGems * gemPrice

    val worldBossReward: WeeklyEtcRewards.WorldBossReward?
        get() = WeeklyEtcRewards.WORLD_BOSS_REWARDS.find { it.tier == worldBossTier }

    val worldBossGold: Int
        get() = if (isWorldBossChecked) {
            WeeklyEtcRewards.calculateWorldBossGold(worldBossTier, marketPrices)
        } else 0

    val totalLifeStones: Int
        get() {
            val customEnergy = customEnergyStr.toIntOrNull() ?: 0
            return if (customEnergy > 0) {
                (customEnergy * 0.2).toInt()
            } else {
                lifeDays * WeeklyEtcRewards.LIFE_STONES_PER_4000_ENERGY
            }
        }

    val directSaleGold: Int
        get() {
            val bundles = totalLifeStones / 100.0
            val feePerBundle = if (rawStonePrice <= 1) 0.0 else ceil(rawStonePrice * 0.05)
            return (bundles * (rawStonePrice - feePerBundle)).toInt()
        }

    val lifeGold: Int
        get() = if (salesMode == "직접") {
            directSaleGold
        } else {
            selectedRecipeResult?.let { result ->
                val recipe = result.recipe
                val batches = totalLifeStones.toDouble() / recipe.stonesNeeded.toDouble()
                val subItemCost = if (recipe.subItemName != null && recipe.subItemCount > 0) {
                    (marketPrices[recipe.subItemName]?.price ?: 0) * recipe.subItemCount
                } else 0
                val actualGoldSpentPerBatch = subItemCost + (recipe.baseFee * (1.0 - feeReduction / 100.0))
                (batches * (result.expectedYield * result.netSellingPrice - actualGoldSpentPerBatch)).toInt()
            } ?: 0
        }

    val worldBossTierRangeText: String
        get() = WeeklyEtcRewards.getWorldBossTierRangeText(worldBossTier)

    // HomeworkVM.kt 프로퍼티 추가
    var highestCombatPowerCharName by mutableStateOf("")
        private set

    val isMainExpeditionCharacter: Boolean
        get() = highestCombatPowerCharName.isEmpty() || _character.value?.name == highestCombatPowerCharName


    // ETC 탭 사용자 이벤트 핸들러
    fun refreshMarketPrices() {
        if (isRefreshingPrices) return
        viewModelScope.launch {
            isRefreshingPrices = true
            try {
                val fetched = APIRemote.fetchMarketPrices()
                if (fetched.isNotEmpty()) {
                    marketPriceStorage.savePrices(fetched)
                    marketPrices = fetched
                    priceUpdatedAt = marketPriceStorage.getUpdatedAt()
                }
            } catch (_: Exception) {
            } finally {
                isRefreshingPrices = false
            }
        }
    }

    fun updateGuardianStage(delta: Int) {
        guardianStage = (guardianStage + delta).coerceIn(0, 15)
    }

    fun updateAdventureDays(delta: Int) {
        adventureDays = (adventureDays + delta).coerceIn(0, 7)
    }

    fun updateWorldBossTier(delta: Int) {
        worldBossTier = (worldBossTier + delta).coerceIn(1, 9)
    }

    fun updateWorldBossChecked(checked: Boolean) {
        isWorldBossChecked = checked
    }

    fun updateLifeDays(delta: Int) {
        lifeDays = (lifeDays + delta).coerceIn(0, 7)
    }

    fun updateCustomEnergy(input: String) {
        customEnergyStr = input.filter { it.isDigit() }
    }

    fun updateSalesMode(mode: String) {
        salesMode = mode
    }

    fun selectCraftRecipe(recipeName: String) {
        selectedRecipeName = recipeName
    }

    fun saveEstateEffects(newFeeReduction: Float, newGreatSuccess: Float) {
        feeReduction = newFeeReduction
        greatSuccess = newGreatSuccess
        marketPriceStorage.saveEstateEffects(newFeeReduction, newGreatSuccess)
    }

    // 1. [반영] 버튼 클릭 시: 화면 입력값(plusGold)만 갱신 (DB 변경은 '완료' 클릭 시 확정)
    fun applyCalculatedEtcToPlusGold() {
        plusGold = totalCalculatedTradeable.toString()
        calcETCGold()
    }

    // 주간 골드 보상 2개 제한 검증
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

        return if (count < 2) {
            true
        } else {
            if (!hasAlertShownInSession) {
                showGoldLimitAlert = true
                hasAlertShownInSession = true
            }
            false
        }
    }

    var afterTradeableGold by mutableStateOf(0)
    var afterBoundGold by mutableStateOf(0)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private var isInitialLoaded = false

    private fun getCharacter(charName: String) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.getCharacterByName(charName).collect { character ->
                _character.value = character
                if (character != null && !isInitialLoaded) {
                    isInitialLoaded = true
                    restoreCharacterEtcState(character)
                    calcETCGold()
                }
            }
        }
        _isLoading.value = false
    }
    // HomeworkVM.kt 의 restoreCharacterEtcState 교체 (suspend 함수로 변경)
    private suspend fun restoreCharacterEtcState(character: Character) {
        plusGold = character.plusGold
        minusGold = character.minusGold
        boundPlusGold = character.boundPlusGold
        boundMinusGold = character.boundMinusGold

        // 1. 캐릭터 개별 설정 로드 (가디언 프론티어)
        guardianStage = character.etcSetting.guardianStage

        // 2. 원정대 공통 설정 로드 (모험의 섬, 월드보스, 생활)
        val exp = marketPriceStorage.loadExpeditionEtcSetting()
        adventureDays = exp.adventureDays
        lifeDays = exp.lifeDays
        customEnergyStr = exp.customEnergyStr
        salesMode = exp.salesMode
        selectedRecipeName = exp.selectedRecipeName

        // 원정대 전체 캐릭터 중 최고 전투력을 기준으로 월드보스 초기 단계 계산
        worldBossTier = if (!exp.isWorldBossChecked && exp.worldBossTier == 1) {
            val allChars = characterRepository.getAll().first()
            val maxCombatPowerChar = allChars.maxByOrNull {
                it.combatPower.replace(",", "").toDoubleOrNull() ?: 0.0
            }
            val highestCpStr = maxCombatPowerChar?.combatPower ?: character.combatPower
            WeeklyEtcRewards.getDefaultWorldBossTier(highestCpStr)
        } else {
            exp.worldBossTier
        }
        isWorldBossChecked = exp.isWorldBossChecked

        // 원정대 전체 캐릭터 중 최고 전투력 캐릭터 판별
        val allChars = characterRepository.getAll().first()
        val maxCombatPowerChar = allChars.maxByOrNull {
            it.combatPower.replace(",", "").toDoubleOrNull() ?: 0.0
        }
        highestCombatPowerCharName = maxCombatPowerChar?.name ?: character.name

        val highestCpStr = maxCombatPowerChar?.combatPower ?: character.combatPower
        worldBossTier = if (!exp.isWorldBossChecked && exp.worldBossTier == 1) {
            WeeklyEtcRewards.getDefaultWorldBossTier(highestCpStr)
        } else {
            exp.worldBossTier
        }
        isWorldBossChecked = exp.isWorldBossChecked
    }
    init {
        getCharacter(charName)
    }
    fun onDelete() {
        viewModelScope.launch(Dispatchers.IO) {
            _character.value?.let { characterRepository.delete(it) }
        }
    }
    fun onAvatarClick(character: Character?) {
        character?.let {
            viewModelScope.launch(Dispatchers.IO) {
                val nextMode = if (!character.characterImage.isNullOrEmpty()) {
                    (character.avatarImage + 1) % 3
                } else {
                    if (character.avatarImage == 1) 2 else 1
                }
                characterRepository.update(character.copy(avatarImage = nextMode))
            }
        }
    }
    fun plusGoldValue(newValue: String) { plusGold = newValue.filter { it.isDigit() } }
    fun minusGoldValue(newValue: String) { minusGold = newValue.filter { it.isDigit() } }
    fun boundPlusGoldValue(newValue: String) { boundPlusGold = newValue.filter { it.isDigit() } }
    fun boundMinusGoldValue(newValue: String) { boundMinusGold = newValue.filter { it.isDigit() } }
    var etcGold by mutableStateOf(0)
    fun calcETCGold() {
        etcGold = (plusGold.toIntOrNull() ?: 0) - (minusGold.toIntOrNull() ?: 0)
    }
    var totalGold by mutableStateOf(0)
    fun updateTotalGold(ad: Int, sd: Int, ev: Int) {
        calcETCGold()
        totalGold = ad + sd + ev + etcGold
    }
    fun updateTotalGold(
        adTradeable: Int, adBound: Int,
        sdTradeable: Int, sdBound: Int,
        evTradeable: Int, evBound: Int
    ) {
        calcETCGold()
        val tradeableExtra = (plusGold.toIntOrNull() ?: 0) - (minusGold.toIntOrNull() ?: 0)
        val boundExtra = (boundPlusGold.toIntOrNull() ?: 0) - (boundMinusGold.toIntOrNull() ?: 0)
        afterTradeableGold = adTradeable + sdTradeable + evTradeable + tradeableExtra
        afterBoundGold = adBound + sdBound + evBound + boundExtra
        totalGold = afterTradeableGold + afterBoundGold
    }
    var expanded by mutableStateOf(false)
    fun expand() { expanded = true }
    fun close() { expanded = false }
    val headerTitle = Raid.Name.RAID_LIST
    var selectedTab by mutableStateOf(0)
    fun moveHeader(index: Int) { selectedTab = index }
    private fun updateCharacterDetail(characterDetail: SearchedCharacterDetail, arkPassive: ArkPassive) {
        _character.value?.let {
            val newDetail = it.copy(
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
                if (characterDetail != null && arkPassive != null) {
                    updateCharacterDetail(characterDetail, arkPassive)
                }
            }
            getCharacter(characterName)
        }
        doneSnackbar(snackbarHostState = snackbarHostState, text = SnackbarMessage.RELOAD)
    }
    private fun doneSnackbar(snackbarHostState: SnackbarHostState, text: String) {
        viewModelScope.launch {
            val job = launch { snackbarHostState.showSnackbar(message = text) }
            delay(2000L)
            job.cancel()
        }
    }
    fun onDoneClick(abyssDungeon: AbyssDungeonVM, shadowRaid: ShadowRaidVM, eventRaid: EventRaidVM) {
        val originalCharacter = _character.value ?: return
        val updatedCheckList = buildUpdatedCheckList(originalCharacter.checkList, abyssDungeon, shadowRaid, eventRaid)
        val updatedRaidInfo = buildUpdatedRaidInfo(originalCharacter.raidPhaseInfo, abyssDungeon, shadowRaid, eventRaid)
        val (weeklyTradeable, weeklyBound) = calculateWeeklyGoals(abyssDungeon, shadowRaid, eventRaid)
        val (earnedRaidTradeable, earnedRaidBound) = calculateEarnedRaidGolds(updatedRaidInfo, abyssDungeon, shadowRaid, eventRaid)
        val tradeableExtra = (plusGold.toIntOrNull() ?: 0) - (minusGold.toIntOrNull() ?: 0)
        val boundExtra = (boundPlusGold.toIntOrNull() ?: 0) - (boundMinusGold.toIntOrNull() ?: 0)
        val updatedCharacter = originalCharacter.copy(
            weeklyGold = weeklyTradeable,
            boundWeeklyGold = weeklyBound,
            plusGold = plusGold.ifEmpty { "0" },
            minusGold = minusGold.ifEmpty { "0" },
            boundPlusGold = boundPlusGold.ifEmpty { "0" },
            boundMinusGold = boundMinusGold.ifEmpty { "0" },
            earnGold = earnedRaidTradeable + tradeableExtra,
            boundEarnGold = earnedRaidBound + boundExtra,
            checkList = updatedCheckList,
            raidPhaseInfo = updatedRaidInfo,
            etcSetting = EtcSetting(
                guardianStage = guardianStage,
                adventureDays = adventureDays,
                lifeDays = lifeDays,
                customEnergyStr = customEnergyStr,
                salesMode = salesMode,
                selectedRecipeName = selectedRecipeName,
                worldBossTier = worldBossTier,
                isWorldBossChecked = isWorldBossChecked,
            )
        )
        // onDoneClick() 내부에 추가 (유저가 '반영' 버튼을 안 누르고 바로 '완료'를 눌러도 원정대 설정 유지)
        val currentOwner = marketPriceStorage.loadExpeditionEtcSetting().ownerCharName
        marketPriceStorage.saveExpeditionEtcSetting(
            MarketPriceStorage.ExpeditionEtcSetting(
                adventureDays = adventureDays,
                worldBossTier = worldBossTier,
                isWorldBossChecked = isWorldBossChecked,
                lifeDays = lifeDays,
                customEnergyStr = customEnergyStr,
                salesMode = salesMode,
                selectedRecipeName = selectedRecipeName,
                ownerCharName = currentOwner
            )
        )

        viewModelScope.launch(Dispatchers.IO) {
            val prevSetting = marketPriceStorage.loadExpeditionEtcSetting()
            val prevOwner = prevSetting.ownerCharName
            val currentCharName = updatedCharacter.name

            // 1. 기존에 다른 캐릭터가 원정대 공통 골드를 보유하고 있었다면 해당 캐릭터에서 원정대 수익 차감
            if (prevOwner.isNotEmpty() && prevOwner != currentCharName) {
                val prevSharedGold = calcSavedExpeditionGold(prevSetting)
                if (prevSharedGold > 0) {
                    val allChars = characterRepository.getAll().first()
                    allChars.find { it.name == prevOwner }?.let { prevChar ->
                        val cleanedPlus = ((prevChar.plusGold.toIntOrNull() ?: 0) - prevSharedGold).coerceAtLeast(0)
                        val cleanedEarn = (prevChar.earnGold - prevSharedGold).coerceAtLeast(0)
                        characterRepository.update(
                            prevChar.copy(
                                plusGold = cleanedPlus.toString(),
                                earnGold = cleanedEarn
                            )
                        )
                    }
                }
            }

            // 2. 원정대 공통 설정 및 소유 캐릭터 확정 저장
            marketPriceStorage.saveExpeditionEtcSetting(
                MarketPriceStorage.ExpeditionEtcSetting(
                    adventureDays = adventureDays,
                    worldBossTier = worldBossTier,
                    isWorldBossChecked = isWorldBossChecked,
                    lifeDays = lifeDays,
                    customEnergyStr = customEnergyStr,
                    salesMode = salesMode,
                    selectedRecipeName = selectedRecipeName,
                    ownerCharName = currentCharName
                )
            )

            // 3. 현재 캐릭터 DB 저장
            characterRepository.update(updatedCharacter)
        }
    }

    private fun calcSavedExpeditionGold(setting: MarketPriceStorage.ExpeditionEtcSetting): Int {
        val adv = setting.adventureDays * WeeklyEtcRewards.ADVENTURE_ISLAND_GEMS_PER_DAY * gemPrice
        val wb = if (setting.isWorldBossChecked) {
            WeeklyEtcRewards.calculateWorldBossGold(setting.worldBossTier, marketPrices)
        } else 0

        val customE = setting.customEnergyStr.toIntOrNull() ?: 0
        val stones = if (customE > 0) {
            (customE * 0.2).toInt()
        } else {
            setting.lifeDays * WeeklyEtcRewards.LIFE_STONES_PER_4000_ENERGY
        }

        val life = if (setting.salesMode == "직접") {
            val bundles = stones / 100.0
            val fee = if (rawStonePrice <= 1) 0.0 else ceil(rawStonePrice * 0.05)
            (bundles * (rawStonePrice - fee)).toInt()
        } else {
            val recipe = WeeklyEtcRewards.DEFAULT_RECIPES.find { it.name == setting.selectedRecipeName }
            val profitRes = profitResults.find { it.recipe.name == setting.selectedRecipeName }
            if (recipe != null && profitRes != null) {
                val batches = stones.toDouble() / recipe.stonesNeeded.toDouble()
                val subCost = if (recipe.subItemName != null && recipe.subItemCount > 0) {
                    (marketPrices[recipe.subItemName]?.price ?: 0) * recipe.subItemCount
                } else 0
                val spent = subCost + (recipe.baseFee * (1.0 - feeReduction / 100.0))
                (batches * (profitRes.expectedYield * profitRes.netSellingPrice - spent)).toInt().coerceAtLeast(0)
            } else 0
        }

        return adv + wb + maxOf(0, life)
    }


    private fun buildUpdatedCheckList(
        original: CheckList,
        abyssDungeon: AbyssDungeonVM,
        shadowRaid: ShadowRaidVM,
        eventRaid: EventRaidVM
    ): CheckList {
        return original.copy(
            abyssDungeon = listOf(
                original.abyssDungeon[0].copy(
                    phases = listOf(
                        original.abyssDungeon[0].phases[0].copy(
                            difficulty = abyssDungeon.cathedral.onePhase.level,
                            isClear = abyssDungeon.cathedralCheck && abyssDungeon.cathedral.onePhase.clearCheck,
                            mCheck = abyssDungeon.cathedralCheck && abyssDungeon.cathedral.onePhase.seeMoreCheck,
                            isBoundSeeMore = abyssDungeon.cathedral.onePhase.isBoundSeeMore
                        ),
                        original.abyssDungeon[0].phases[1].copy(
                            difficulty = abyssDungeon.cathedral.twoPhase.level,
                            isClear = abyssDungeon.cathedralCheck && abyssDungeon.cathedral.twoPhase.clearCheck,
                            mCheck = abyssDungeon.cathedralCheck && abyssDungeon.cathedral.twoPhase.seeMoreCheck,
                            isBoundSeeMore = abyssDungeon.cathedral.twoPhase.isBoundSeeMore
                        ),
                    ),
                    isCheck = abyssDungeon.cathedralCheck,
                    isCompanionMode = abyssDungeon.cathedral.isCompanionMode,
                    isGoldCheck = abyssDungeon.cathedral.isGoldCheck
                ),
            ),
            shadow = listOf(
                original.shadow[0].copy(
                    phases = listOf(
                        original.shadow[0].phases[0].copy(
                            difficulty = shadowRaid.serca.onePhase.level,
                            isClear = shadowRaid.sercaCheck && shadowRaid.serca.onePhase.clearCheck,
                            mCheck = shadowRaid.sercaCheck && shadowRaid.serca.onePhase.seeMoreCheck,
                            isBoundSeeMore = shadowRaid.serca.onePhase.isBoundSeeMore
                        ),
                        original.shadow[0].phases[1].copy(
                            difficulty = shadowRaid.serca.twoPhase.level,
                            isClear = shadowRaid.sercaCheck && shadowRaid.serca.twoPhase.clearCheck,
                            mCheck = shadowRaid.sercaCheck && shadowRaid.serca.twoPhase.seeMoreCheck,
                            isBoundSeeMore = shadowRaid.serca.twoPhase.isBoundSeeMore
                        )
                    ),
                    isCheck = shadowRaid.sercaCheck,
                    isCompanionMode = shadowRaid.serca.isCompanionMode,
                    isGoldCheck = shadowRaid.serca.isGoldCheck
                ),
                original.shadow[1].copy(
                    phases = listOf(
                        original.shadow[1].phases[0].copy(
                            difficulty = shadowRaid.belgardin.onePhase.level,
                            isClear = shadowRaid.belgardinCheck && shadowRaid.belgardin.onePhase.clearCheck,
                            mCheck = shadowRaid.belgardinCheck && shadowRaid.belgardin.onePhase.seeMoreCheck,
                            isBoundSeeMore = shadowRaid.belgardin.onePhase.isBoundSeeMore
                        ),
                        original.shadow[1].phases[1].copy(
                            difficulty = shadowRaid.belgardin.twoPhase.level,
                            isClear = shadowRaid.belgardinCheck && shadowRaid.belgardin.twoPhase.clearCheck,
                            mCheck = shadowRaid.belgardinCheck && shadowRaid.belgardin.twoPhase.seeMoreCheck,
                            isBoundSeeMore = shadowRaid.belgardin.twoPhase.isBoundSeeMore
                        )
                    ),
                    isCheck = shadowRaid.belgardinCheck,
                    isCompanionMode = shadowRaid.belgardin.isCompanionMode,
                    isGoldCheck = shadowRaid.belgardin.isGoldCheck
                )
            ),
            event = listOf(
                original.event[0].copy(
                    phases = listOf(
                        original.event[0].phases[0].copy(
                            difficulty = eventRaid.event.onePhase.level,
                            isClear = eventRaid.eventCheck && eventRaid.event.onePhase.clearCheck,
                            mCheck = eventRaid.eventCheck && eventRaid.event.onePhase.seeMoreCheck,
                            isBoundSeeMore = eventRaid.event.onePhase.isBoundSeeMore
                        )
                    ),
                    isCheck = eventRaid.eventCheck,
                    isCompanionMode = eventRaid.event.isCompanionMode,
                    isGoldCheck = eventRaid.event.isGoldCheck
                )
            )
        )
    }
    private fun buildUpdatedRaidInfo(
        original: RaidPhaseInfo,
        abyssDungeon: AbyssDungeonVM,
        shadowRaid: ShadowRaidVM,
        eventRaid: EventRaidVM
    ): RaidPhaseInfo {
        return original.copy(
            eventPhase = if (!eventRaid.eventCheck) 0 else original.eventPhase,
            eventTotalGold = if (!eventRaid.eventCheck) 0 else original.eventTotalGold,
            cathedralPhase = if (!abyssDungeon.cathedralCheck) 0 else original.cathedralPhase,
            cathedralTotalGold = if (!abyssDungeon.cathedralCheck) 0 else original.cathedralTotalGold,
            belgardinPhase = if (!shadowRaid.belgardinCheck) 0 else original.belgardinPhase,
            belgardinTotalGold = if (!shadowRaid.belgardinCheck) 0 else original.belgardinTotalGold,
            sercaPhase = if (!shadowRaid.sercaCheck) 0 else original.sercaPhase,
            sercaTotalGold = if (!shadowRaid.sercaCheck) 0 else original.sercaTotalGold,
        )
    }
    private fun calculateWeeklyGoals(
        abyssDungeon: AbyssDungeonVM,
        shadowRaid: ShadowRaidVM,
        eventRaid: EventRaidVM
    ): Pair<Int, Int> {
        val cathedralT = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) abyssDungeon.cathedral.tradeableGold else 0
        val cathedralB = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) abyssDungeon.cathedral.boundGold else 0
        val sercaT = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) shadowRaid.serca.tradeableGold else 0
        val sercaB = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) shadowRaid.serca.boundGold else 0
        val belgardinT = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) shadowRaid.belgardin.tradeableGold else 0
        val belgardinB = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) shadowRaid.belgardin.boundGold else 0
        val eventT = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck) eventRaid.event.tradeableGold else 0
        val eventB = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck) eventRaid.event.boundGold else 0
        return Pair(cathedralT + sercaT + belgardinT + eventT, cathedralB + sercaB + belgardinB + eventB)
    }
    private fun calculateEarnedRaidGolds(
        raidInfo: RaidPhaseInfo,
        abyssDungeon: AbyssDungeonVM,
        shadowRaid: ShadowRaidVM,
        eventRaid: EventRaidVM
    ): Pair<Int, Int> {
        val earnedCathedralT = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) {
            when (raidInfo.cathedralPhase) {
                1 -> abyssDungeon.cathedral.onePhase.tradeableGold
                2 -> abyssDungeon.cathedral.tradeableGold
                else -> 0
            }
        } else 0
        val earnedCathedralB = if (abyssDungeon.cathedralCheck && abyssDungeon.cathedral.isGoldCheck) {
            when (raidInfo.cathedralPhase) {
                1 -> abyssDungeon.cathedral.onePhase.boundGold
                2 -> abyssDungeon.cathedral.boundGold
                else -> 0
            }
        } else 0
        val earnedSercaT = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) {
            when (raidInfo.sercaPhase) {
                1 -> shadowRaid.serca.onePhase.tradeableGold
                2 -> shadowRaid.serca.tradeableGold
                else -> 0
            }
        } else 0
        val earnedSercaB = if (shadowRaid.sercaCheck && shadowRaid.serca.isGoldCheck) {
            when (raidInfo.sercaPhase) {
                1 -> shadowRaid.serca.onePhase.boundGold
                2 -> shadowRaid.serca.boundGold
                else -> 0
            }
        } else 0
        val earnedBelgardinT = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) {
            when (raidInfo.belgardinPhase) {
                1 -> shadowRaid.belgardin.onePhase.tradeableGold
                2 -> shadowRaid.belgardin.tradeableGold
                else -> 0
            }
        } else 0
        val earnedBelgardinB = if (shadowRaid.belgardinCheck && shadowRaid.belgardin.isGoldCheck) {
            when (raidInfo.belgardinPhase) {
                1 -> shadowRaid.belgardin.onePhase.boundGold
                2 -> shadowRaid.belgardin.boundGold
                else -> 0
            }
        } else 0
        val earnedEventT = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck && raidInfo.eventPhase == 1) {
            eventRaid.event.onePhase.tradeableGold
        } else 0
        val earnedEventB = if (Raid.IS_EVENT_RAID_OPEN && eventRaid.eventCheck && eventRaid.event.isGoldCheck && raidInfo.eventPhase == 1) {
            eventRaid.event.onePhase.boundGold
        } else 0
        return Pair(
            earnedCathedralT + earnedSercaT + earnedBelgardinT + earnedEventT,
            earnedCathedralB + earnedSercaB + earnedBelgardinB + earnedEventB
        )
    }
}