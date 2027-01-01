package com.hongmyeoun.goldcalc.model.homework

import com.hongmyeoun.goldcalc.model.lostArkApi.ItemPriceInfo
import com.hongmyeoun.goldcalc.model.roomDB.character.Character
import kotlin.math.ceil

object WeeklyEtcRewards {
    val GUARDIAN_FRONTIER_GEMS = listOf(
        0, 41, 45, 50, 70, 87, 100, 108, 116, 125, 133, 141, 149, 158, 166, 208
    )

    const val ADVENTURE_ISLAND_GEMS_PER_DAY = 11

    const val LIFE_STONES_PER_4000_ENERGY = 800

    data class CraftingRecipe(
        val name: String,
        val stonesNeeded: Int,
        val baseFee: Int,
        val bundleCount: Int,
        val isEssential: Boolean,
        val subItemName: String? = null, // 상위 배틀아이템 제작 시 필요한 하위 아이템명
        val subItemCount: Int = 0        // 필요한 하위 아이템 개수
    )

    // 12월 23일 패치 이후 실제 인게임 레시피 10종 확정
    val DEFAULT_RECIPES = listOf(
        CraftingRecipe("장신구 마력핵", 300, 600, 10, true),
        CraftingRecipe("루멘테르 융화 재료", 120, 520, 10, true),
        CraftingRecipe("보구 마력핵", 900, 1800, 10, true),
        CraftingRecipe("아드로핀 물약", 30, 30, 3, false),
        CraftingRecipe("암흑 수류탄", 15, 15, 3, false),
        CraftingRecipe("빛나는 정령의 회복약", 38, 30, 2, false, subItemName = "정령의 회복약", subItemCount = 3),
        CraftingRecipe("정령의 회복약", 25, 30, 3, false),
        CraftingRecipe("빛나는 암흑 수류탄", 15, 15, 2, false, subItemName = "암흑 수류탄", subItemCount = 3),
        CraftingRecipe("각성 물약", 25, 30, 3, false),
        CraftingRecipe("화염 수류탄", 15, 15, 3, false)
    )

    data class CraftingProfitResult(
        val recipe: CraftingRecipe,
        val itemPriceInfo: ItemPriceInfo?,
        val totalCost: Double,
        val expectedYield: Double,
        val netSellingPrice: Double,
        val profitMarginPercent: Double
    )

    fun calculateProfits(
        prices: Map<String, ItemPriceInfo>,
        feeReductionPercent: Float,
        greatSuccessBonusPercent: Float
    ): List<CraftingProfitResult> {
        val stoneInfo = prices["생명의 결정"]
        val rawStonePrice = stoneInfo?.price ?: 0
        val bundleCount = stoneInfo?.bundleCount ?: 100
        val unitStonePrice = rawStonePrice.toDouble() / bundleCount.coerceAtLeast(1)

        val results = mutableListOf<CraftingProfitResult>()

        for (recipe in DEFAULT_RECIPES) {
            val itemInfo = prices[recipe.name]
            val itemPrice = itemInfo?.price ?: 0

            // 하위 재료 아이템 비용 (예: 빛정가 -> 정가 3개 가격, 빛암수 -> 암수 3개 가격)
            val subItemCost = if (recipe.subItemName != null && recipe.subItemCount > 0) {
                val subPrice = prices[recipe.subItemName]?.price ?: 0
                subPrice * recipe.subItemCount
            } else {
                0
            }

            // 총 제작 원가 = (생명의 결정 단가 × 개수) + 하위 재료 비용 + 수수료 할인 적용 골드
            val totalCost = (recipe.stonesNeeded * unitStonePrice) +
                    subItemCost +
                    (recipe.baseFee * (1.0 - feeReductionPercent / 100.0))

            // 기대 생산량 = 1회 생산 개수 × (1 + 기본 대성공 5% + 영지 대성공 증가%)
            val greatSuccessRate = 0.05 + (greatSuccessBonusPercent / 100.0)
            val expectedYield = recipe.bundleCount * (1.0 + greatSuccessRate)

            // 인게임 거래소 수수료 규칙: 1골드는 0원, 2골드 이상은 ceil(가격 * 0.05) 차감
            val marketFee = if (itemPrice <= 1) 0.0 else ceil(itemPrice * 0.05)
            val netSellingPrice = (itemPrice - marketFee).coerceAtLeast(0.0)
            val expectedRevenue = expectedYield * netSellingPrice

            val profitMarginPercent = if (totalCost > 0) {
                ((expectedRevenue - totalCost) / totalCost) * 100.0
            } else 0.0

            results.add(
                CraftingProfitResult(
                    recipe = recipe,
                    itemPriceInfo = itemInfo,
                    totalCost = totalCost,
                    expectedYield = expectedYield,
                    netSellingPrice = netSellingPrice,
                    profitMarginPercent = profitMarginPercent
                )
            )
        }

        // 필수 3종 최상단 고정 + 나머지는 원가이익률 -10.0% 이상이면서 이익률 높은 순 정렬
        val essential = results.filter { it.recipe.isEssential }
        val others = results
            .filter { !it.recipe.isEssential && it.profitMarginPercent >= -10.0 }
            .sortedByDescending { it.profitMarginPercent }
        return essential + others

    }

    data class WorldBossReward(
        val tier: Int,
        val minCombatPower: Double,
        val radiantGems: Int,
        val destructionStones: Int,
        val guardianStones: Int,
        val armorCore: Int,
        val accessoryCore: Int
    )

    val WORLD_BOSS_REWARDS = listOf(
        WorldBossReward(1, 0.0,     83,  177, 531,  6,  18),
        WorldBossReward(2, 1100.0,  91,  195, 585,  7,  21),
        WorldBossReward(3, 2200.0,  100, 230, 690,  8,  24),
        WorldBossReward(4, 4750.0,  108, 283, 849,  10, 30),
        WorldBossReward(5, 6100.0,  116, 372, 1116, 13, 39),
        WorldBossReward(6, 7500.0,  125, 425, 1275, 14, 42),
        WorldBossReward(7, 9600.0,  133, 478, 1434, 16, 48),
        WorldBossReward(8, 12700.0, 141, 531, 1593, 18, 54),
        WorldBossReward(9, 16100.0, 149, 620, 1860, 21, 63)
    )

    fun getDefaultWorldBossTier(combatPowerStr: String): Int {
        val cp = combatPowerStr.replace(",", "").toDoubleOrNull() ?: 0.0
        return WORLD_BOSS_REWARDS.lastOrNull { cp >= it.minCombatPower }?.tier ?: 1
    }

    fun calculateWorldBossGold(tier: Int, prices: Map<String, ItemPriceInfo>): Int {
        val reward = WORLD_BOSS_REWARDS.find { it.tier == tier } ?: return 0

        fun getUnitPrice(name: String): Double {
            val info = prices[name] ?: return 0.0
            return info.price.toDouble() / info.bundleCount.coerceAtLeast(1)
        }

        // 1. 전 구간 거래 가능: 1레벨 광휘의 보석
        var total = reward.radiantGems * getUnitPrice("1레벨 광휘의 보석")

        // 2. 4단계 이상 거래 가능: 생명의 파괴석, 생명의 수호석
        if (tier >= 4) {
            total += reward.destructionStones * getUnitPrice("생명의 파괴석")
            total += reward.guardianStones * getUnitPrice("생명의 수호석")
        }

        // 3. 8단계 이상 거래 가능: 보구 마력핵, 장신구 마력핵
        if (tier >= 8) {
            total += reward.armorCore * getUnitPrice("보구 마력핵")
            total += reward.accessoryCore * getUnitPrice("장신구 마력핵")
        }

        return total.toInt()
    }

    fun getWorldBossTierRangeText(tier: Int): String {
        return when (tier) {
            1 -> "0 ~ 1,099"
            2 -> "1,100 ~ 2,199"
            3 -> "2,200 ~ 4,749"
            4 -> "4,750 ~ 6,099"
            5 -> "6,100 ~ 7,499"
            6 -> "7,500 ~ 9,599"
            7 -> "9,600 ~ 12,699"
            8 -> "12,700 ~ 16,099"
            9 -> "16,100 ~"
            else -> ""
        }
    }

    fun recalculateCharactersGuardianGold(
        characters: List<Character>,
        oldGemPrice: Int,
        newGemPrice: Int
    ): List<Character> {
        if (oldGemPrice == newGemPrice || oldGemPrice <= 0) return characters
        return characters.map { char ->
            val stage = char.etcSetting.guardianStage
            val isCheck = char.etcSetting.isGuardianCheck
            if (stage > 0 && isCheck) {
                val gems = GUARDIAN_FRONTIER_GEMS.getOrElse(stage) { 0 }
                val oldGold = gems * oldGemPrice
                val newGold = gems * newGemPrice
                val deltaWeekly = newGold - oldGold

                val newWeeklyGold = (char.weeklyGold + deltaWeekly).coerceAtLeast(0)
                val newEarnGold = if (char.etcSetting.isGuardianCleared) {
                    (char.earnGold + deltaWeekly).coerceAtLeast(0)
                } else {
                    char.earnGold
                }

                char.copy(
                    weeklyGold = newWeeklyGold,
                    earnGold = newEarnGold
                )
            } else {
                char
            }
        }
    }
}
