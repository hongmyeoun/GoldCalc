package com.hongmyeoun.goldcalc.model.homework

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hongmyeoun.goldcalc.model.lostArkApi.ItemPriceInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketPriceStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("market_price_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_PRICES = "key_market_prices"
        private const val KEY_UPDATED_AT = "key_updated_at"
        private const val KEY_FEE_REDUCTION = "key_fee_reduction"
        private const val KEY_GREAT_SUCCESS = "key_great_success"
    }

    fun savePrices(prices: Map<String, ItemPriceInfo>) {
        val json = gson.toJson(prices)
        prefs.edit()
            .putString(KEY_PRICES, json)
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun loadPrices(): Map<String, ItemPriceInfo> {
        val json = prefs.getString(KEY_PRICES, null) ?: return emptyMap()
        val type = object : TypeToken<Map<String, ItemPriceInfo>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun getUpdatedAt(): Long {
        return prefs.getLong(KEY_UPDATED_AT, 0L)
    }

    fun saveEstateEffects(feeReduction: Float, greatSuccess: Float) {
        prefs.edit()
            .putFloat(KEY_FEE_REDUCTION, feeReduction)
            .putFloat(KEY_GREAT_SUCCESS, greatSuccess)
            .apply()
    }

    fun getFeeReduction(): Float {
        return prefs.getFloat(KEY_FEE_REDUCTION, 0f)
    }

    fun getGreatSuccess(): Float {
        return prefs.getFloat(KEY_GREAT_SUCCESS, 0f)
    }

    // MarketPriceStorage.kt 내부에 추가
    data class ExpeditionEtcSetting(
        val adventureDays: Int = 0,
        val worldBossTier: Int = 1,
        val isWorldBossChecked: Boolean = false,
        val lifeDays: Int = 0,
        val customEnergyStr: String = "",
        val salesMode: String = "직접",
        val selectedRecipeName: String? = null,
        val clearedAdventureDays: Int = 0,
        val isWorldBossCleared: Boolean = false,
        val clearedLifeDays: Int = 0,
        val isCustomLifeCleared: Boolean = false
    )

    fun saveExpeditionEtcSetting(setting: ExpeditionEtcSetting) {
        prefs.edit()
            .putInt("exp_adventure_days", setting.adventureDays)
            .putInt("exp_wb_tier", setting.worldBossTier)
            .putBoolean("exp_wb_checked", setting.isWorldBossChecked)
            .putInt("exp_life_days", setting.lifeDays)
            .putString("exp_custom_energy", setting.customEnergyStr)
            .putString("exp_sales_mode", setting.salesMode)
            .putString("exp_selected_recipe", setting.selectedRecipeName)
            .putInt("exp_cleared_adventure_days", setting.clearedAdventureDays)
            .putBoolean("exp_is_wb_cleared", setting.isWorldBossCleared)
            .putInt("exp_cleared_life_days", setting.clearedLifeDays)
            .putBoolean("exp_is_custom_life_cleared", setting.isCustomLifeCleared)
            .apply()
    }

    fun loadExpeditionEtcSetting(): ExpeditionEtcSetting {
        val adventureDays = prefs.getInt("exp_adventure_days", 0)
        val lifeDays = prefs.getInt("exp_life_days", 0)
        val clearedAdventureDays = prefs.getInt("exp_cleared_adventure_days", 0).coerceAtMost(adventureDays)
        val clearedLifeDays = prefs.getInt("exp_cleared_life_days", 0).coerceAtMost(lifeDays)

        return ExpeditionEtcSetting(
            adventureDays = adventureDays,
            worldBossTier = prefs.getInt("exp_wb_tier", 1),
            isWorldBossChecked = prefs.getBoolean("exp_wb_checked", false),
            lifeDays = lifeDays,
            customEnergyStr = prefs.getString("exp_custom_energy", "") ?: "",
            salesMode = prefs.getString("exp_sales_mode", "직접") ?: "직접",
            selectedRecipeName = prefs.getString("exp_selected_recipe", null),
            clearedAdventureDays = clearedAdventureDays,
            isWorldBossCleared = prefs.getBoolean("exp_is_wb_cleared", false),
            clearedLifeDays = clearedLifeDays,
            isCustomLifeCleared = prefs.getBoolean("exp_is_custom_life_cleared", false)
        )
    }

}
