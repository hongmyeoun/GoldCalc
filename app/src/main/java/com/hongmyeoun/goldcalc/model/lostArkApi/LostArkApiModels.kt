package com.hongmyeoun.goldcalc.model.lostArkApi

import com.google.gson.annotations.SerializedName

data class MarketSearchRequest(
    @SerializedName("Sort") val sort: String = "GRADE",
    @SerializedName("CategoryCode") val categoryCode: Int,
    @SerializedName("ItemName") val itemName: String,
    @SerializedName("PageNo") val pageNo: Int = 1,
    @SerializedName("SortCondition") val sortCondition: String = "ASC"
)

data class MarketSearchResponse(
    @SerializedName("PageNo") val pageNo: Int,
    @SerializedName("PageSize") val pageSize: Int,
    @SerializedName("TotalCount") val totalCount: Int,
    @SerializedName("Items") val items: List<MarketItemDto>?
)

data class MarketItemDto(
    @SerializedName("Id") val id: Int,
    @SerializedName("Name") val name: String,
    @SerializedName("Grade") val grade: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("BundleCount") val bundleCount: Int,
    @SerializedName("YDayAvgPrice") val yDayAvgPrice: Double,
    @SerializedName("RecentPrice") val recentPrice: Int,
    @SerializedName("CurrentMinPrice") val currentMinPrice: Int
)

data class AuctionSearchRequest(
    @SerializedName("Sort") val sort: String = "BUY_PRICE",
    @SerializedName("SortCondition") val sortCondition: String = "ASC",
    @SerializedName("CategoryCode") val categoryCode: Int,
    @SerializedName("ItemName") val itemName: String,
    @SerializedName("PageNo") val pageNo: Int = 1
)

data class AuctionSearchResponse(
    @SerializedName("PageNo") val pageNo: Int,
    @SerializedName("PageSize") val pageSize: Int,
    @SerializedName("TotalCount") val totalCount: Int,
    @SerializedName("Items") val items: List<AuctionItemDto>?
)

data class AuctionItemDto(
    @SerializedName("Name") val name: String,
    @SerializedName("Grade") val grade: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("BundleCount") val bundleCount: Int,
    @SerializedName("StartPrice") val startPrice: Int,
    @SerializedName("BuyPrice") val buyPrice: Int,
    @SerializedName("YDayAvgPrice") val yDayAvgPrice: Double
)

data class ItemPriceInfo(
    val name: String,
    val price: Int,
    val icon: String,
    val bundleCount: Int
)
