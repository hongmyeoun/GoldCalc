package com.hongmyeoun.goldcalc.model.profile.arkpassive

import com.google.gson.annotations.SerializedName

data class ArkPassive(
    @SerializedName("Title") val title: String?,
    @SerializedName("Icon") val icon: String?,
    @SerializedName("Styles") val styles: List<ArkPassiveStyle>?,
    @SerializedName("Stats") val stats: List<ArkPassiveStat>?
) {
    val isArkPassive: Boolean
        get() = !stats.isNullOrEmpty() || !styles.isNullOrEmpty()

    val points: List<ArkPassivePointCompat>
        get() = stats?.map { stat ->
            ArkPassivePointCompat(
                name = stat.name,
                value = stat.point,
                description = "",
                tooltip = stat.toolTip
            )
        } ?: emptyList()
}

data class ArkPassiveStyle(
    @SerializedName("Name") val name: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("IsLearned") val isLearned: Boolean,
    @SerializedName("Tooltip") val tooltip: String
)

data class ArkPassiveStat(
    @SerializedName("Name") val name: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("Point") val point: Int,
    @SerializedName("ToolTip") val toolTip: String
)

data class ArkPassivePointCompat(
    val name: String,
    val value: Int,
    val description: String,
    val tooltip: String
)

data class ArkPassiveNode(
    val type: String,
    val tier: String,
    val name: String,
    val level: String,
    val icon: String,
    val script: String,
)
