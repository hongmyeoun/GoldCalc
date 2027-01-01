package com.hongmyeoun.goldcalc.viewModel.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.util.fastSumBy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongmyeoun.goldcalc.model.constants.viewConst.SnackbarMessage
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import com.hongmyeoun.goldcalc.model.roomDB.character.CharacterRepository
import com.hongmyeoun.goldcalc.model.roomDB.character.RaidPhaseInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.absoluteValue

@HiltViewModel
class HomeVM @Inject constructor(
    val characterRepository: CharacterRepository,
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

                val extraGold = list.fastSumBy { (it.plusGold.toIntOrNull() ?: 0) - (it.minusGold.toIntOrNull() ?: 0) }
                val boundExtraGold = list.fastSumBy { (it.boundPlusGold.toIntOrNull() ?: 0) - (it.boundMinusGold.toIntOrNull() ?: 0) }
                _totalWeeklyEarnGold.value = list.fastSumBy { it.earnGold } + extraGold
                _totalWeeklyBoundEarnGold.value = list.fastSumBy { it.boundEarnGold } + boundExtraGold

                initProgressBar(list, extraGold)
            }
        }
    }

    private fun initProgressBar(characterList: List<Character>, extraGold: Int) {
        // 유통 골드 목표 및 잔여 계산
        _maxGold.value = characterList.fastSumBy { it.weeklyGold }
        _remainGold.value = _maxGold.value - _totalWeeklyEarnGold.value

        // 귀속 골드 목표 및 잔여 계산
        _maxBoundGold.value = characterList.fastSumBy { it.boundWeeklyGold }
        _remainBoundGold.value = _maxBoundGold.value - _totalWeeklyBoundEarnGold.value

        // 진행률 프로그레스 바 (유통 골드 기준)
        val totalGold = _maxGold.value + extraGold.absoluteValue
        _progressPercentage.value = if (_maxGold.value != 0) 1 - (_remainGold.value.toFloat() / totalGold) else 0.0f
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
                    raidPhaseInfo = RaidPhaseInfo()
                )
            }
            characterRepository.updateAll(resetData)
            _isLoading.value = true
            mainScreenloading()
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
