package com.hongmyeoun.goldcalc.model.lostArkApi

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.hongmyeoun.goldcalc.BuildConfig
import com.hongmyeoun.goldcalc.model.constants.ErrorMessage
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGrid
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridCoreAndGemsTooltips
import com.hongmyeoun.goldcalc.model.profile.arkGrid.ArkGridDetail
import com.hongmyeoun.goldcalc.model.profile.arkpassive.ArkPassive
import com.hongmyeoun.goldcalc.model.profile.engravings.SkillEngravings
import com.hongmyeoun.goldcalc.model.profile.engravings.SkillEngravingsDetail
import com.hongmyeoun.goldcalc.model.profile.equipment.CharacterItem
import com.hongmyeoun.goldcalc.model.profile.equipment.EquipmentDetail
import com.hongmyeoun.goldcalc.model.profile.skills.CombatSkillsDetail
import com.hongmyeoun.goldcalc.model.profile.skills.Skills
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object APIRemote {
    private val API_KEY = BuildConfig.API_KEY
    private val BASE_URL = NetworkConfig.DEV_URL

    val gson: Gson = GsonBuilder().setLenient().create()
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .client(authorizationHeader())
        .build()

    private val lostArkApiService: LostArkApiService = retrofit.create(LostArkApiService::class.java)

    suspend fun getCharacter(characterName: String): Pair<List<SearchedCharacter>?, String?> {
        return withContext(Dispatchers.IO) {
            try {
                val response = lostArkApiService.getCharacters(characterName).execute()
                if (response.isSuccessful) {
                    val characterInfoList = response.body()
                    if (characterInfoList != null) {
                        val primaryCharacter = characterInfoList.find { it.characterName == characterName }
                        val sortedCharacterInfoList = characterInfoList
                            .filter { it.characterName != characterName }
                            .sortedByDescending { parseDoubleWithoutComma(it.itemAvgLevel) }
                            .toMutableList()
                        primaryCharacter?.let { sortedCharacterInfoList.add(0, it) }

                        Pair(sortedCharacterInfoList, null)
                    } else {
                        Pair(null, ErrorMessage.noResult(characterName))
                    }
                } else {
                    Pair(null, ErrorMessage.serverError(response.code()))
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Pair(null, NetworkConfig.NETWORK_ERROR)
            }
        }
    }

    suspend fun getCharDetail(characterName: String): SearchedCharacterDetail? {
        return withContext(Dispatchers.IO) {
            try {
                val characterInfo = lostArkApiService.getCharacters(characterName).execute()
                if (characterInfo.isSuccessful) {
                    val characterInfoList = characterInfo.body()
                    val char = characterInfoList?.find { it.characterName == characterName }
                    if (characterInfoList != null && char != null) {
                        val profilesResponse = lostArkApiService.getCharacterDetail(characterName).execute()
                        if (profilesResponse.isSuccessful) {
                            val charDetail = profilesResponse.body()
                            charDetail?.serverName = char.serverName
                            charDetail
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
    }

    suspend fun getCharEquipment(characterName: String): List<CharacterItem>? {
        return withContext(Dispatchers.IO) {
            try {
                val response = lostArkApiService.getCharacterEquipment(characterName).execute()
                if (response.isSuccessful) {
                    val equipmentList = response.body()
                    equipmentList?.let {
                        val characterEquipmentDetail = EquipmentDetail(it)
                        return@withContext characterEquipmentDetail.getCharacterEquipmentDetails()
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
    }

    suspend fun getCharSkill(characterName: String): List<Skills>? {
        return withContext(Dispatchers.IO) {
            try {
                val response = lostArkApiService.getCharacterSkills(characterName).execute()
                if (response.isSuccessful) {
                    val gemList = response.body()
                    gemList?.let {
                        val characterCombatSkills = CombatSkillsDetail(it)
                        val skills = characterCombatSkills.getSkills()
                        return@withContext skills.sortedByDescending { item -> item.level }
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
    }

    suspend fun getCharEngravings(characterName: String): List<SkillEngravings>? {
        return withContext(Dispatchers.IO) {
            try {
                val response = lostArkApiService.getCharacterEngravings(characterName).execute()
                if (response.isSuccessful) {
                    val engravings = response.body()
                    engravings?.let {
                        val skillEngravingDetail = SkillEngravingsDetail(engravings)
                        val detailedEngravings = skillEngravingDetail.getEngravingsDetail()
                        return@withContext detailedEngravings
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
    }

    suspend fun getCharArkPassive(characterName: String): ArkPassive? {
        return withContext(Dispatchers.IO) {
            try {
                val response = lostArkApiService.getCharacterArkPassive(characterName).execute()
                if (response.isSuccessful) {
                    val arkPassive = response.body()
                    arkPassive?.let {
                        return@withContext it
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
    }

    suspend fun getCharArkGrid(characterName: String): ArkGrid? {
        return withContext(Dispatchers.IO) {
            try {
                val response = lostArkApiService.getCharacterArkGrid(characterName).execute()
                if (response.isSuccessful) {
                    val arkGrid = response.body()
                    arkGrid?.let {
                        return@withContext it
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
    }

    suspend fun getCharArkGridDetail(characterName: String): List<ArkGridCoreAndGemsTooltips>? {
        return withContext(Dispatchers.IO) {
            try {
                val response = lostArkApiService.getCharacterArkGrid(characterName).execute()
                if (response.isSuccessful) {
                    val arkGrid = response.body()
                    arkGrid?.let {
                        val arkgridDetail = ArkGridDetail(it)
                        return@withContext arkgridDetail.getArkGridDetail()
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
        }
    }

    private fun fetchMarketItemsByCategory(
        categoryCode: Int,
        searchName: String,
        targetMap: MutableMap<String, ItemPriceInfo>
    ) {
        val resp = lostArkApiService.searchMarketItems(
            MarketSearchRequest(categoryCode = categoryCode, itemName = searchName)
        ).execute()

        if (resp.isSuccessful) {
            resp.body()?.items?.forEach { dto ->
                val exactName = dto.name.trim()
                if (!targetMap.containsKey(exactName)) {
                    val unitPrice = if (dto.currentMinPrice > 0) dto.currentMinPrice else dto.recentPrice
                    targetMap[exactName] = ItemPriceInfo(
                        name = exactName,
                        price = unitPrice,
                        icon = dto.icon,
                        bundleCount = dto.bundleCount
                    )
                }
            }
        }
    }

    suspend fun fetchMarketPrices(): Map<String, ItemPriceInfo> {
        return withContext(Dispatchers.IO) {
            val result = mutableMapOf<String, ItemPriceInfo>()
            val targetItems = listOf(
                Pair(90000, "생명의 결정"),
                Pair(210000, "1레벨 광휘의 보석"),
                Pair(50000, "루멘테르 융화 재료"),
                Pair(50000, "장신구 마력핵"),
                Pair(50000, "보구 마력핵"),
                Pair(50000, "생명의 파괴석"),
                Pair(50000, "생명의 수호석"),
                Pair(60000, "아드로핀 물약"),
                Pair(60000, "암흑 수류탄"),
                Pair(60000, "정령의 회복약"),
                Pair(60000, "각성 물약"),
                Pair(60000, "화염 수류탄")
            )
            for ((catCode, searchName) in targetItems) {
                if (!result.containsKey(searchName)) {
                    try {
                        fetchMarketItemsByCategory(catCode, searchName, result)
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                    }
                }
            }
            result
        }
    }
    private fun authorizationHeader(): OkHttpClient {
        val httpClient = OkHttpClient.Builder()
        httpClient.addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader(NetworkConfig.API_HEADER, API_KEY)
                .build()
            chain.proceed(request)
        }
        return httpClient.build()
    }
    private fun parseDoubleWithoutComma(value: String): Double {
        return value.replace(",", "").toDouble()
    }
}