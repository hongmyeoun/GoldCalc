package com.hongmyeoun.goldcalc.viewModel.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.util.fastSumBy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongmyeoun.goldcalc.model.constants.viewConst.SnackbarMessage
import com.hongmyeoun.goldcalc.model.homework.MarketPriceStorage
import com.hongmyeoun.goldcalc.model.homework.WeeklyEtcRewards
import com.hongmyeoun.goldcalc.model.lostArkApi.ItemPriceInfo
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.model.roomDB.character.RaidPhaseInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.absoluteValue
import kotlin.math.ceil

@HiltViewModel
class HomeVM @Inject constructor(
    val characterRepository: CharacterRepository,
    val marketPriceStorage: MarketPriceStorage,
) : ViewModel() {
    private val _characters = MutableStateFlow<List<Character>>(emptyList())
    val characters: StateFlow<List<Character>> = _characters

    private val _showDialog = MutableStateFlow(false)
    val showDialog: StateFlow<Boolean> = _showDialog
    fun onDismissRequest() {
        _showDialog.value = false
    }

    fun onClicked() {
        _showDialog.value = true
    }

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private fun mainScreenloading() {
        viewModelScope.launch {
            delay(1000)
            _isLoading.value = false
        }
    }

    // 원정대 주간 수입 관련 상태
    private val _expeditionSetting = MutableStateFlow(marketPriceStorage.loadExpeditionEtcSetting())
    val expeditionSetting: StateFlow<MarketPriceStorage.ExpeditionEtcSetting> = _expeditionSetting

    private val _expeditionTargetGold = MutableStateFlow(0)
    val expeditionTargetGold: StateFlow<Int> = _expeditionTargetGold

    private val _expeditionEarnedGold = MutableStateFlow(0)
    val expeditionEarnedGold: StateFlow<Int> = _expeditionEarnedGold

    var isRefreshingPrices by mutableStateOf(false)
        private set

    val priceUpdatedAt: Long
        get() = marketPriceStorage.getUpdatedAt()

    val priceElapsedText: String
        get() {
            val updatedAt = priceUpdatedAt
            if (updatedAt == 0L) return "시세 정보 없음"
            val diffSec = (System.currentTimeMillis() - updatedAt) / 1000
            return when {
                diffSec < 60 -> "방금 전 시세"
                diffSec < 3600 -> "${diffSec / 60}분 전 시세"
                diffSec < 86400 -> "${diffSec / 3600}시간 전 시세"
                else -> "${diffSec / 86400}일 전 시세"
            }
        }

    fun refreshMarketPrices() {
        if (isRefreshingPrices) return
        viewModelScope.launch(Dispatchers.IO) {
            isRefreshingPrices = true
            try {
                val oldPrices = marketPriceStorage.loadPrices()
                val oldGemPrice = oldPrices["1레벨 광휘의 보석"]?.price ?: 0

                val fetched = com.hongmyeoun.goldcalc.model.lostArkApi.APIRemote.fetchMarketPrices()
                if (fetched.isNotEmpty()) {
                    val newGemPrice = fetched["1레벨 광휘의 보석"]?.price ?: 0
                    marketPriceStorage.savePrices(fetched)

                    if (oldGemPrice != newGemPrice && oldGemPrice > 0) {
                        val allChars = characterRepository.getAll().first()
                        val updatedChars = WeeklyEtcRewards.recalculateCharactersGuardianGold(allChars, oldGemPrice, newGemPrice)
                        characterRepository.updateAll(updatedChars)
                    }

                    refreshExpedition()
                }
            } catch (_: Exception) {
            } finally {
                isRefreshingPrices = false
            }
        }
    }

    fun refreshExpedition() {
        val setting = marketPriceStorage.loadExpeditionEtcSetting()
        _expeditionSetting.value = setting

        val prices = marketPriceStorage.loadPrices()
        val gemPrice = prices["1레벨 광휘의 보석"]?.price ?: 0

        val advTargetGold = setting.adventureDays * WeeklyEtcRewards.ADVENTURE_ISLAND_GEMS_PER_DAY * gemPrice
        val wbTargetGold = if (setting.isWorldBossChecked) WeeklyEtcRewards.calculateWorldBossGold(setting.worldBossTier, prices) else 0

        val customEnergy = setting.customEnergyStr.toIntOrNull() ?: 0
        val targetStones = if (customEnergy > 0) {
            (customEnergy * 0.2).toInt()
        } else {
            setting.lifeDays * WeeklyEtcRewards.LIFE_STONES_PER_4000_ENERGY
        }
        val lifeTargetGold = calculateLifeGoldForStones(targetStones, setting.salesMode, setting.selectedRecipeName, prices)

        _expeditionTargetGold.value = advTargetGold + wbTargetGold + maxOf(0, lifeTargetGold)

        val advEarnedGold = setting.clearedAdventureDays * WeeklyEtcRewards.ADVENTURE_ISLAND_GEMS_PER_DAY * gemPrice
        val wbEarnedGold = if (setting.isWorldBossCleared) WeeklyEtcRewards.calculateWorldBossGold(setting.worldBossTier, prices) else 0

        val earnedStones = if (customEnergy > 0) {
            if (setting.isCustomLifeCleared) (customEnergy * 0.2).toInt() else 0
        } else if (setting.lifeDays > 0) {
            (setting.clearedLifeDays * WeeklyEtcRewards.LIFE_STONES_PER_4000_ENERGY)
        } else {
            0
        }
        val lifeEarnedGold = calculateLifeGoldForStones(earnedStones, setting.salesMode, setting.selectedRecipeName, prices)

        _expeditionEarnedGold.value = advEarnedGold + wbEarnedGold + maxOf(0, lifeEarnedGold)

        recalculateTotals(_characters.value)
    }

    private fun calculateLifeGoldForStones(stones: Int, salesMode: String, recipeName: String?, prices: Map<String, ItemPriceInfo>): Int {
        val rawStonePrice = prices["생명의 결정"]?.price ?: 0
        val feeReduction = marketPriceStorage.getFeeReduction()
        val greatSuccess = marketPriceStorage.getGreatSuccess()

        return if (salesMode == "직접") {
            val bundles = stones / 100.0
            val feePerBundle = if (rawStonePrice <= 1) 0.0 else ceil(rawStonePrice * 0.05)
            (bundles * (rawStonePrice - feePerBundle)).toInt()
        } else {
            val recipe = WeeklyEtcRewards.DEFAULT_RECIPES.find { it.name == recipeName }
            val profitResults = WeeklyEtcRewards.calculateProfits(prices, feeReduction, greatSuccess)
            val profitRes = profitResults.find { it.recipe.name == recipeName }
            if (recipe != null && profitRes != null) {
                val batches = stones.toDouble() / recipe.stonesNeeded.toDouble()
                val subItemCost = if (recipe.subItemName != null && recipe.subItemCount > 0) {
                    (prices[recipe.subItemName]?.price ?: 0) * recipe.subItemCount
                } else 0
                val actualGoldSpentPerBatch = subItemCost + (recipe.baseFee * (1.0 - feeReduction / 100.0))
                (batches * (profitRes.expectedYield * profitRes.netSellingPrice - actualGoldSpentPerBatch)).toInt()
            } else {
                val bundles = stones / 100.0
                val feePerBundle = if (rawStonePrice <= 1) 0.0 else ceil(rawStonePrice * 0.05)
                (bundles * (rawStonePrice - feePerBundle)).toInt()
            }
        }
    }

    fun onExpeditionAdventureClick() {
        val setting = marketPriceStorage.loadExpeditionEtcSetting()
        if (setting.adventureDays > 0) {
            val nextCleared = (setting.clearedAdventureDays + 1) % (setting.adventureDays + 1)
            marketPriceStorage.saveExpeditionEtcSetting(setting.copy(clearedAdventureDays = nextCleared))
            refreshExpedition()
        }
    }

    fun onExpeditionWorldBossClick() {
        val setting = marketPriceStorage.loadExpeditionEtcSetting()
        if (setting.isWorldBossChecked) {
            val nextCleared = !setting.isWorldBossCleared
            marketPriceStorage.saveExpeditionEtcSetting(setting.copy(isWorldBossCleared = nextCleared))
            refreshExpedition()
        }
    }

    fun onExpeditionLifeClick() {
        val setting = marketPriceStorage.loadExpeditionEtcSetting()
        val customEnergy = setting.customEnergyStr.toIntOrNull() ?: 0
        if (customEnergy > 0) {
            val nextCleared = !setting.isCustomLifeCleared
            marketPriceStorage.saveExpeditionEtcSetting(setting.copy(isCustomLifeCleared = nextCleared))
            refreshExpedition()
        } else if (setting.lifeDays > 0) {
            val nextCleared = (setting.clearedLifeDays + 1) % (setting.lifeDays + 1)
            marketPriceStorage.saveExpeditionEtcSetting(setting.copy(clearedLifeDays = nextCleared))
            refreshExpedition()
        }
    }

    // 1. 유통 골드 (원정대 전체 합계)
    private val _totalWeeklyEarnGold = MutableStateFlow(0)
    val totalWeeklyEarnGold: StateFlow<Int> = _totalWeeklyEarnGold

    private val _remainGold = MutableStateFlow(0)
    val remainGold: StateFlow<Int> = _remainGold

    private val _maxGold = MutableStateFlow(0)
    val maxGold: StateFlow<Int> = _maxGold

    // 2. 귀속 골드 (원정대 전체 합계)
    private val _totalWeeklyBoundEarnGold = MutableStateFlow(0)
    val totalWeeklyBoundEarnGold: StateFlow<Int> = _totalWeeklyBoundEarnGold

    private val _remainBoundGold = MutableStateFlow(0)
    val remainBoundGold: StateFlow<Int> = _remainBoundGold

    private val _maxBoundGold = MutableStateFlow(0)
    val maxBoundGold: StateFlow<Int> = _maxBoundGold

    private fun getCharacters() {
        viewModelScope.launch(Dispatchers.IO) {
            characterRepository.getAll().collect { list ->
                _characters.value = list
                refreshExpedition()
            }
        }
    }

    private fun recalculateTotals(characterList: List<Character>) {
        val characterEarnGold = characterList.fastSumBy { it.earnGold }
        val expeditionEarned = _expeditionEarnedGold.value

        _totalWeeklyEarnGold.value = characterEarnGold + expeditionEarned
        _totalWeeklyBoundEarnGold.value = characterList.fastSumBy { it.boundEarnGold }

        initProgressBar(characterList)
    }

    private fun initProgressBar(characterList: List<Character>) {
        val characterMaxGold = characterList.fastSumBy { it.weeklyGold }
        val expeditionTarget = _expeditionTargetGold.value
        val expeditionEarned = _expeditionEarnedGold.value

        // 유통 골드 목표 및 잔여 계산
        val netTradeableExtra = characterList.fastSumBy { (it.plusGold.toIntOrNull() ?: 0) - (it.minusGold.toIntOrNull() ?: 0) }
        _maxGold.value = (characterMaxGold + expeditionTarget + netTradeableExtra).coerceAtLeast(0)
        _remainGold.value = (_maxGold.value - _totalWeeklyEarnGold.value).coerceAtLeast(0)

        // 귀속 골드 목표 및 잔여 계산
        val netBoundExtra = characterList.fastSumBy { (it.boundPlusGold.toIntOrNull() ?: 0) - (it.boundMinusGold.toIntOrNull() ?: 0) }
        _maxBoundGold.value = (characterList.fastSumBy { it.boundWeeklyGold } + netBoundExtra).coerceAtLeast(0)
        _remainBoundGold.value = (_maxBoundGold.value - _totalWeeklyBoundEarnGold.value).coerceAtLeast(0)

        // 진척도 프로그레스 바 계산
        val characterEarnGold = characterList.fastSumBy { it.earnGold }
        val totalTradeableExtraVolume = characterList.fastSumBy { (it.plusGold.toIntOrNull() ?: 0) + (it.minusGold.toIntOrNull() ?: 0) }
        val totalTargetVolume = characterMaxGold + expeditionTarget + totalTradeableExtraVolume

        val completedExtraVolume = characterList.fastSumBy {
            (if (it.etcSetting.isPlusGoldCleared) (it.plusGold.toIntOrNull() ?: 0) else 0) +
            (if (it.etcSetting.isMinusGoldCleared) (it.minusGold.toIntOrNull() ?: 0) else 0)
        }
        val pureRaidAndGuardianEarned = characterEarnGold - characterList.fastSumBy {
            (if (it.etcSetting.isPlusGoldCleared) (it.plusGold.toIntOrNull() ?: 0) else 0) -
            (if (it.etcSetting.isMinusGoldCleared) (it.minusGold.toIntOrNull() ?: 0) else 0)
        }
        val completedVolume = pureRaidAndGuardianEarned + expeditionEarned + completedExtraVolume

        _progressPercentage.value = if (totalTargetVolume > 0) {
            (completedVolume.toFloat() / totalTargetVolume.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }

    private val _progressPercentage = MutableStateFlow(0.0f)
    val progressPercentage: StateFlow<Float> = _progressPercentage

    private var clickPressedTime = 0L

    // 두번 클릭해야 초기화가 진행됨
    fun onReset(snackbarHostState: SnackbarHostState) {
        val currentTime = System.currentTimeMillis()

        if (currentTime - clickPressedTime <= 2000L) {
            reset()
            doneSnackbar(
                snackbarHostState = snackbarHostState,
                text = SnackbarMessage.HW_INIT,
                delay = 1500L
            )
            clickPressedTime = 0L
        } else {
            doneSnackbar(
                snackbarHostState = snackbarHostState,
                text = SnackbarMessage.HW_INIT_WARN,
                delay = 750L
            )
        }
        clickPressedTime = currentTime
    }

    private fun reset() {
        viewModelScope.launch(Dispatchers.IO) {
            val resetData = _characters.value.map {
                it.copy(
                    earnGold = 0,
                    boundEarnGold = 0, // 초기화 시 귀속 획득 골드도 0으로 리셋
                    raidPhaseInfo = RaidPhaseInfo(),
                    etcSetting = it.etcSetting.copy(
                        isGuardianCleared = false,
                        isPlusGoldCleared = false,
                        isMinusGoldCleared = false,
                        isBoundPlusGoldCleared = false,
                        isBoundMinusGoldCleared = false
                    )
                )
            }
            characterRepository.updateAll(resetData)

            val expSetting = marketPriceStorage.loadExpeditionEtcSetting()
            marketPriceStorage.saveExpeditionEtcSetting(
                expSetting.copy(
                    clearedAdventureDays = 0,
                    isWorldBossCleared = false,
                    clearedLifeDays = 0,
                    isCustomLifeCleared = false
                )
            )

            _isLoading.value = true
            mainScreenloading()
            refreshExpedition()
        }
    }

    private fun doneSnackbar(snackbarHostState: SnackbarHostState, text: String, delay: Long = 2000L) {
        viewModelScope.launch {
            val job = launch {
                snackbarHostState.showSnackbar(message = text)
            }
            delay(delay)
            job.cancel()
        }
    }

    init {
        getCharacters()
        mainScreenloading()
    }
}
