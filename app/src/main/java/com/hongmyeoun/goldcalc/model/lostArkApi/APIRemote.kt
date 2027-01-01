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
                    // 실패 처리
                    Pair(null, ErrorMessage.serverError(response.code()))
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                // 네트워크 또는 파싱 오류 처리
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
                        } else{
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

    suspend fun fetchMarketPrices(): Map<String, ItemPriceInfo> {
        return withContext(Dispatchers.IO) {
            val result = mutableMapOf<String, ItemPriceInfo>()

            // 모든 품목(생명의 결정, 1레벨 광휘의 보석, 영지 제작품, 배틀아이템)을 거래소 API 단일 엔드포인트로 조회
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
                        val resp = lostArkApiService.searchMarketItems(
                            MarketSearchRequest(categoryCode = catCode, itemName = searchName)
                        ).execute()
                        if (resp.isSuccessful) {
                            val items = resp.body()?.items
                            if (items.isNullOrEmpty()) {
                            } else {
                                items.forEach { dto ->
                                    val exactName = dto.name.trim()
                                    if (!result.containsKey(exactName)) {
                                        val unitPrice = if (dto.currentMinPrice > 0) dto.currentMinPrice else dto.recentPrice
                                        result[exactName] = ItemPriceInfo(
                                            name = exactName,
                                            price = unitPrice,
                                            icon = dto.icon,
                                            bundleCount = dto.bundleCount
                                        )
                                    }
                                }
                            }
                        } else {
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                    }
                }
            }

            result
        }
    }


//    suspend fun fetchMarketPrices(): Map<String, ItemPriceInfo> {
//        return withContext(Dispatchers.IO) {
//            val result = mutableMapOf<String, ItemPriceInfo>()
//            try {
//                // 1. 생명의 결정
//                val lifeStoneResp = lostArkApiService.searchMarketItems(
//                    MarketSearchRequest(categoryCode = 90000, itemName = "생명의 결정")
//                ).execute()
//                if (lifeStoneResp.isSuccessful) {
//                    lifeStoneResp.body()?.items?.firstOrNull()?.let { item ->
//                        val stat = item.stats?.firstOrNull()
//                        val currentMin = stat?.currentMinPrice ?: 0
//                        val recent = stat?.recentPrice ?: 0
//                        val unitPrice = if (currentMin > 0) currentMin else recent
//                        result["생명의 결정"] = ItemPriceInfo(
//                            name = item.name,
//                            price = unitPrice,
//                            icon = item.icon,
//                            bundleCount = item.bundleCount
//                        )
//                    }
//                }
//
//                // 2. 1레벨 광휘의 보석
//                val gemResp = lostArkApiService.searchAuctionItems(
//                    AuctionSearchRequest(categoryCode = 210000, itemName = "1레벨 광휘의 보석")
//                ).execute()
//                if (gemResp.isSuccessful) {
//                    gemResp.body()?.items?.firstOrNull()?.let { item ->
//                        val buyPrice = if (item.buyPrice > 0) item.buyPrice else item.startPrice
//                        result["1레벨 광휘의 보석"] = ItemPriceInfo(
//                            name = item.name,
//                            price = buyPrice,
//                            icon = item.icon,
//                            bundleCount = item.bundleCount
//                        )
//                    }
//                }
//
//                // 3. 영지 제작 아이템 및 주요 배틀아이템
//                val craftItems = listOf(
//                    Pair(50010, "장신구 마력핵"),
//                    Pair(50010, "루멘테르 융화 재료"),
//                    Pair(50010, "보구 마력핵"),
//                    Pair(60100, "아드로핀 물약"),
//                    Pair(60100, "암흑 수류탄"),
//                    Pair(60100, "빛나는 정령의 회복약"),
//                    Pair(60100, "정령의 회복약"),
//                    Pair(60100, "각성 물약"),
//                    Pair(60100, "화염 수류탄")
//                )
//                for ((catCode, itemName) in craftItems) {
//                    if (!result.containsKey(itemName)) {
//                        val resp = lostArkApiService.searchMarketItems(
//                            MarketSearchRequest(categoryCode = catCode, itemName = itemName)
//                        ).execute()
//                        if (resp.isSuccessful) {
//                            resp.body()?.items?.firstOrNull()?.let { item ->
//                                val stat = item.stats?.firstOrNull()
//                                val currentMin = stat?.currentMinPrice ?: 0
//                                val recent = stat?.recentPrice ?: 0
//                                val unitPrice = if (currentMin > 0) currentMin else recent
//                                result[itemName] = ItemPriceInfo(
//                                    name = item.name,
//                                    price = unitPrice,
//                                    icon = item.icon,
//                                    bundleCount = item.bundleCount
//                                )
//                            }
//                        }
//                    }
//                }
//            } catch (e: Exception) {
//                if (e is CancellationException) throw e
//            }
//            result
//        }
//    }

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
