package com.hongmyeoun.goldcalc.model.constants.raid

data class RewardBundle(
    val destructionStone: Int = 0,
    val guardianStone: Int = 0,
    val coreLabel: String = "",
    val coreCount: Int = 0,
    val gearLabel: String = "",
    val gearCount: Int = 0,
    val clearMedal: Int = 0,
    val extraItems: List<String> = emptyList()
)

data class PhaseRewardDetail(
    val phase: Int,
    val clearReward: RewardBundle,
    val seeMoreReward: RewardBundle,
    val specialDrops: List<String> = emptyList()
)

data class RaidDifficultyReward(
    val minCombatPower: Int,
    val coreRateText: String,
    val gearRateText: String,
    val phases: List<PhaseRewardDetail>
)

data class PhaseRewardUiModel(
    val phase: Int,
    val clearTradeableGold: Int,
    val clearBoundGold: Int,
    val seeMoreCost: Int,
    val clearReward: RewardBundle,
    val seeMoreReward: RewardBundle,
    val specialDrops: List<String>
)

data class RaidRewardSummaryUiModel(
    val totalClearTradeableGold: Int,
    val totalClearBoundGold: Int,
    val totalSeeMoreCost: Int,
    val totalClearDestruction: Int,
    val totalClearGuardian: Int,
    val totalSeeMoreDestruction: Int,
    val totalSeeMoreGuardian: Int,
    val totalMedal: Int
)

data class RaidRewardDialogUiState(
    val availableDifficulties: List<String>,
    val selectedDifficulty: String,
    val minCombatPower: Int,
    val coreRateText: String,
    val gearRateText: String,
    val phases: List<PhaseRewardUiModel>,
    val summary: RaidRewardSummaryUiModel
)

object RaidClearRewardData {
    val data = mapOf(
        // 1. 세르카
        Raid.Name.SERCA to mapOf(
            Raid.Difficulty.KR_NORMAL to RaidDifficultyReward(
                minCombatPower = 1250,
                coreRateText = "영웅 66.9%, 전설 30.03%, 유물 3%, 고대 0.07% (영웅 6회 연속 획득 시 7회째 전설 이상 확정)",
                gearRateText = "희귀 60%, 영웅 40%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(15, 45, "영웅~고대 코어", 3, "희귀~영웅 장신구", 2, 1300),
                        seeMoreReward = RewardBundle(30, 90, "영웅~고대 코어", 3, "희귀~영웅 장신구", 2)
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(15, 45, "영웅~고대 코어", 3, "희귀~영웅 장신구", 2, 2100),
                        seeMoreReward = RewardBundle(40, 120, "영웅~고대 코어", 3, "희귀~영웅 장신구", 2)
                    )
                )
            ),
            Raid.Difficulty.KR_HARD to RaidDifficultyReward(
                minCombatPower = 2650,
                coreRateText = "전설 90%, 유물 9%, 고대 1% (전설 29회 연속 획득 시 30회째 유물 이상 확정)",
                gearRateText = "영웅 60%, 전설 40%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(20, 60, "전설~고대 코어", 3, "영웅~전설 장신구", 2, 1300, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(35, 105, "전설~고대 코어", 3, "영웅~전설 장신구", 2, 0, listOf("에스더의 기운"))
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(30, 90, "전설~고대 코어", 3, "영웅~전설 장신구", 2, 2100, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(50, 150, "전설~고대 코어", 3, "영웅~전설 장신구", 2, 0, listOf("에스더의 기운"))
                    )
                )
            ),
            Raid.Difficulty.KR_MASTER to RaidDifficultyReward(
                minCombatPower = 4400,
                coreRateText = "전설 90%, 유물 9%, 고대 1% (전설 29회 연속 획득 시 30회째 유물 이상 확정)",
                gearRateText = "전설 70%, 유물 30%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(35, 105, "전설~고대 코어", 4, "전설~유물 장신구", 2, 1300, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(60, 180, "전설~고대 코어", 4, "전설~유물 장신구", 2, 0, listOf("에스더의 기운"))
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(50, 150, "전설~고대 코어", 4, "전설~유물 장신구", 2, 2100, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(80, 240, "전설~고대 코어", 4, "전설~유물 장신구", 2, 0, listOf("에스더의 기운"))
                    )
                )
            ),
            Raid.Difficulty.KR_NIGHTMARE to RaidDifficultyReward(
                minCombatPower = 6900,
                coreRateText = "전설 90%, 유물 9%, 고대 1% (전설 29회 연속 획득 시 30회째 유물 이상 확정)",
                gearRateText = "유물 70%, 고대 27%, 특수 고대(+3%옵션) 2.4%, 특수 고대(+6% 옵션) 0.5%, 특수 고대(+10% 옵션) 0.1%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(40, 120, "전설~고대 코어", 5, "유물~고대 장신구", 3, 1300, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(70, 210, "전설~고대 코어", 5, "유물~고대 장신구", 3, 0, listOf("에스더의 기운")),
                        specialDrops = listOf("에스더의 기운")
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(60, 180, "전설~고대 코어", 5, "유물~고대 장신구", 3, 2100, listOf("고대 보구 조율석 2개", "고대 장신구 조율석 6개", "에스더의 기운")),
                        seeMoreReward = RewardBundle(90, 270, "전설~고대 코어", 5, "유물~고대 장신구", 3, 0, listOf("고대 보구 조율석 2개", "고대 장신구 조율석 6개", "에스더의 기운")),
                        specialDrops = listOf("에스더의 기운", "고통의 마녀 빗자루", "비명의 마녀 빗자루", "가시의 마녀 빗자루", "코르부스의 황금 가시 이동 효과 상자")
                    )
                )
            )
        ),

        // 2. 벨가르딘
        Raid.Name.BELGARDIN to mapOf(
            Raid.Difficulty.KR_NORMAL to RaidDifficultyReward(
                minCombatPower = 2000,
                coreRateText = "전설 90%, 유물 9%, 고대 1% (전설 29회 연속 획득 시 30회째 유물 이상 확정)",
                gearRateText = "희귀 60%, 영웅 40%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(20, 60, "전설~고대 코어", 4, "희귀~영웅 장비", 2, 1700),
                        seeMoreReward = RewardBundle(30, 90, "전설~고대 코어", 4, "희귀~영웅 장비", 2)
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(30, 90, "전설~고대 코어", 4, "희귀~영웅 장비", 2, 2700),
                        seeMoreReward = RewardBundle(50, 150, "전설~고대 코어", 4, "희귀~영웅 장비", 2)
                    )
                )
            ),
            Raid.Difficulty.KR_HARD to RaidDifficultyReward(
                minCombatPower = 3400,
                coreRateText = "전설 84%, 유물 14%, 고대 2% (유물 69회 연속 획득 시 70회째 고대 이상 확정)",
                gearRateText = "영웅 60%, 전설 40%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(35, 105, "전설~고대 코어", 4, "영웅~전설 장비", 2, 1700, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(60, 180, "전설~고대 코어", 4, "영웅~전설 장비", 2, 0, listOf("에스더의 기운"))
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(50, 150, "전설~고대 코어", 4, "영웅~전설 장비", 2, 2700, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(80, 240, "전설~고대 코어", 4, "영웅~전설 장비", 2, 0, listOf("에스더의 기운"))
                    )
                )
            ),
            Raid.Difficulty.KR_MASTER to RaidDifficultyReward(
                minCombatPower = 5700,
                coreRateText = "전설 84%, 유물 14%, 고대 2% (유물 69회 연속 획득 시 70회째 고대 이상 확정)",
                gearRateText = "전설 60%, 유물 25%, 고대 15%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(40, 120, "전설~고대 코어", 5, "전설~고대 장비", 2, 1700, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(65, 195, "전설~고대 코어", 5, "전설~고대 장비", 2, 0, listOf("에스더의 기운"))
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(60, 180, "전설~고대 코어", 5, "전설~고대 장비", 2, 2700, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(90, 270, "전설~고대 코어", 5, "전설~고대 장비", 2, 0, listOf("에스더의 기운"))
                    )
                )
            ),
            Raid.Difficulty.KR_NIGHTMARE to RaidDifficultyReward(
                minCombatPower = 8800,
                coreRateText = "전설 84%, 유물 14%, 고대 2% (유물 69회 연속 획득 시 70회째 고대 이상 확정)",
                gearRateText = "유물 70%, 고대 27%, 특수 고대(+3%옵션) 2.4%, 특수 고대(+6% 옵션) 0.5%, 특수 고대(+10% 옵션) 0.1%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(45, 135, "전설~고대 코어", 5, "유물~고대 장비", 3, 1700, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(70, 210, "전설~고대 코어", 5, "유물~고대 장비", 3, 0, listOf("에스더의 기운")),
                        specialDrops = listOf("에스더의 기운")
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(70, 210, "전설~고대 코어", 5, "유물~고대 장비", 3, 2700, listOf("고대 무기 조율석 2개", "고대 방어구 조율석 6개", "에스더의 기운")),
                        seeMoreReward = RewardBundle(110, 330, "전설~고대 코어", 5, "유물~고대 장비", 3, 0, listOf("고대 무기 조율석 2개", "고대 방어구 조율석 6개", "에스더의 기운")),
                        specialDrops = listOf("에스더의 기운", "MVP 배경 거룩한 안식의 묘원")
                    )
                )
            )
        ),

        // 3. 지평의 성당
        Raid.Name.CATHEDRAL to mapOf(
            Raid.Difficulty.KR_NORMAL to RaidDifficultyReward(
                minCombatPower = 1000,
                coreRateText = "영웅 66.9%, 전설 30.03%, 유물 3%, 고대 0.07% (영웅 6회 연속 획득 시 7회째 전설 이상 확정)",
                gearRateText = "희귀 60%, 영웅 40%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(15, 45, "영웅~고대 코어", 3, "희귀~영웅 장비/장신구", 2, 1300),
                        seeMoreReward = RewardBundle(30, 90, "영웅~고대 코어", 3, "희귀~영웅 장비/장신구", 2)
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(25, 75, "영웅~고대 코어", 3, "희귀~영웅 장비/장신구", 2, 2100),
                        seeMoreReward = RewardBundle(40, 120, "영웅~고대 코어", 3, "희귀~영웅 장비/장신구", 2)
                    )
                )
            ),
            Raid.Difficulty.KR_HARD to RaidDifficultyReward(
                minCombatPower = 2350,
                coreRateText = "전설 90%, 유물 9%, 고대 1% (전설 29회 연속 획득 시 30회째 유물 이상 확정)",
                gearRateText = "영웅 60%, 전설 40%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(20, 60, "전설~고대 코어", 3, "영웅~전설 장비/장신구", 2, 1300, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(35, 105, "전설~고대 코어", 3, "희귀~영웅 장비/장신구", 2, 0, listOf("에스더의 기운")),
                        specialDrops = listOf("에스더의 기운")
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(30, 90, "전설~고대 코어", 3, "희귀~영웅 장비/장신구", 2, 2100, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(50, 150, "전설~고대 코어", 3, "희귀~영웅 장비/장신구", 2, 0, listOf("에스더의 기운")),
                        specialDrops = listOf("에스더의 기운")
                    )
                )
            ),
            Raid.Difficulty.KR_MASTER to RaidDifficultyReward(
                minCombatPower = 3900,
                coreRateText = "전설 90%, 유물 9%, 고대 1% (전설 29회 연속 획득 시 30회째 유물 이상 확정)",
                gearRateText = "영웅 40%, 전설 60%",
                phases = listOf(
                    PhaseRewardDetail(
                        phase = 1,
                        clearReward = RewardBundle(35, 105, "전설~고대 코어", 4, "전설~고대 장비/장신구", 2, 1300, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(60, 180, "전설~고대 코어", 4, "희귀~영웅 장비/장신구", 2, 0, listOf("에스더의 기운")),
                        specialDrops = listOf("에스더의 기운")
                    ),
                    PhaseRewardDetail(
                        phase = 2,
                        clearReward = RewardBundle(50, 150, "전설~고대 코어", 4, "희귀~영웅 장비/장신구", 2, 2100, listOf("에스더의 기운")),
                        seeMoreReward = RewardBundle(80, 240, "전설~고대 코어", 4, "희귀~영웅 장비/장신구", 2, 0, listOf("에스더의 기운")),
                        specialDrops = listOf("에스더의 기운")
                    )
                )
            )
        )
    )

    fun getDialogUiState(
        raidName: String,
        isCompanionMode: Boolean,
        requestedDifficulty: String
    ): RaidRewardDialogUiState {
        val raidData = data[raidName] ?: emptyMap()
        val availableDifficulties = raidData.keys.toList()
        val filteredDifficulties = availableDifficulties.filter { diff ->
            if (isCompanionMode) {
                diff == Raid.Difficulty.KR_NORMAL || diff == Raid.Difficulty.KR_HARD || diff == Raid.Difficulty.KR_MASTER
            } else {
                diff != Raid.Difficulty.KR_NORMAL
            }
        }
        val selectedDifficulty = if (requestedDifficulty in filteredDifficulties) {
            requestedDifficulty
        } else {
            filteredDifficulties.firstOrNull() ?: availableDifficulties.firstOrNull() ?: Raid.Difficulty.KR_NORMAL
        }

        val diffReward = raidData[selectedDifficulty]

        fun getGold(phaseIndex: Int): Triple<Int, Int, Int> {
            val p = phaseIndex - 1
            return when (raidName) {
                Raid.Name.CATHEDRAL -> {
                    if (isCompanionMode) {
                        val clearList = Gold.Companion.Cathedral.clear[selectedDifficulty] ?: listOf(0, 0)
                        val seeMoreList = Gold.Companion.Cathedral.seeMore[selectedDifficulty] ?: listOf(0, 0)
                        Triple(0, clearList.getOrNull(p) ?: 0, seeMoreList.getOrNull(p) ?: 0)
                    } else {
                        val boundList = Gold.Party.Cathedral.clearBound[selectedDifficulty] ?: listOf(0, 0)
                        val seeMoreList = Gold.Party.Cathedral.seeMore[selectedDifficulty] ?: listOf(0, 0)
                        Triple(0, boundList.getOrNull(p) ?: 0, seeMoreList.getOrNull(p) ?: 0)
                    }
                }
                Raid.Name.SERCA -> {
                    if (isCompanionMode) {
                        val clearList = Gold.Companion.Serca.clear[selectedDifficulty] ?: listOf(0, 0)
                        val seeMoreList = Gold.Companion.Serca.seeMore[selectedDifficulty] ?: listOf(0, 0)
                        Triple(0, clearList.getOrNull(p) ?: 0, seeMoreList.getOrNull(p) ?: 0)
                    } else {
                        val tList = Gold.Party.Serca.clearTradeable[selectedDifficulty] ?: listOf(0, 0)
                        val bList = Gold.Party.Serca.clearBound[selectedDifficulty] ?: listOf(0, 0)
                        val seeMoreList = Gold.Party.Serca.seeMore[selectedDifficulty] ?: listOf(0, 0)
                        Triple(tList.getOrNull(p) ?: 0, bList.getOrNull(p) ?: 0, seeMoreList.getOrNull(p) ?: 0)
                    }
                }
                Raid.Name.BELGARDIN -> {
                    if (isCompanionMode) {
                        val clearList = Gold.Companion.Belgardin.clear[selectedDifficulty] ?: listOf(0, 0)
                        val seeMoreList = Gold.Companion.Belgardin.seeMore[selectedDifficulty] ?: listOf(0, 0)
                        Triple(0, clearList.getOrNull(p) ?: 0, seeMoreList.getOrNull(p) ?: 0)
                    } else {
                        val tList = Gold.Party.Belgardin.clearTradeable[selectedDifficulty] ?: listOf(0, 0)
                        val bList = Gold.Party.Belgardin.clearBound[selectedDifficulty] ?: listOf(0, 0)
                        val seeMoreList = Gold.Party.Belgardin.seeMore[selectedDifficulty] ?: listOf(0, 0)
                        Triple(tList.getOrNull(p) ?: 0, bList.getOrNull(p) ?: 0, seeMoreList.getOrNull(p) ?: 0)
                    }
                }
                else -> Triple(0, 0, 0)
            }
        }

        val phases = diffReward?.phases?.map { pd ->
            val (tg, bg, smc) = getGold(pd.phase)
            val cr = if (isCompanionMode) pd.clearReward.copy(extraItems = pd.clearReward.extraItems.filter { !it.contains("에스더의 기운") }) else pd.clearReward
            val sr = if (isCompanionMode) pd.seeMoreReward.copy(extraItems = pd.seeMoreReward.extraItems.filter { !it.contains("에스더의 기운") }) else pd.seeMoreReward
            val sd = if (isCompanionMode) pd.specialDrops.filter { !it.contains("에스더의 기운") } else pd.specialDrops
            PhaseRewardUiModel(
                phase = pd.phase,
                clearTradeableGold = tg,
                clearBoundGold = bg,
                seeMoreCost = smc,
                clearReward = cr,
                seeMoreReward = sr,
                specialDrops = sd
            )
        } ?: emptyList()

        var totalTradeable = 0
        var totalBound = 0
        var totalSeeMoreCost = 0
        var totalDestructClear = 0
        var totalGuardianClear = 0
        var totalDestructSeeMore = 0
        var totalGuardianSeeMore = 0
        var totalMedal = 0

        phases.forEach { p ->
            totalTradeable += p.clearTradeableGold
            totalBound += p.clearBoundGold
            totalSeeMoreCost += p.seeMoreCost
            totalDestructClear += p.clearReward.destructionStone
            totalGuardianClear += p.clearReward.guardianStone
            totalDestructSeeMore += p.seeMoreReward.destructionStone
            totalGuardianSeeMore += p.seeMoreReward.guardianStone
            totalMedal += p.clearReward.clearMedal
        }

        val summary = RaidRewardSummaryUiModel(
            totalClearTradeableGold = totalTradeable,
            totalClearBoundGold = totalBound,
            totalSeeMoreCost = totalSeeMoreCost,
            totalClearDestruction = totalDestructClear,
            totalClearGuardian = totalGuardianClear,
            totalSeeMoreDestruction = totalDestructSeeMore,
            totalSeeMoreGuardian = totalGuardianSeeMore,
            totalMedal = totalMedal
        )

        return RaidRewardDialogUiState(
            availableDifficulties = filteredDifficulties,
            selectedDifficulty = selectedDifficulty,
            minCombatPower = diffReward?.minCombatPower ?: 0,
            coreRateText = diffReward?.coreRateText ?: "",
            gearRateText = diffReward?.gearRateText ?: "",
            phases = phases,
            summary = summary
        )
    }
}
