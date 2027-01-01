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
}
