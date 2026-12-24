package com.hongmyeoun.goldcalc.model.profile.engravings

import com.google.gson.annotations.SerializedName

data class SkillEngravingsAndEffects(
    @SerializedName("Effects") val effects: List<SkillEffect>?
)

data class SkillEffect(
    @SerializedName("Name") val name: String,
    @SerializedName("Description") val description: String,
    @SerializedName("Grade") val grade: String,
    @SerializedName("Level") val level: Int,
    @SerializedName("EnhanceLevel") val enhanceLevel: Int
)

data class SkillEngravings(
    val name: String,
    val level: String,
    val description: String,
    val grade: String,
    val enhanceLevel: Int,
    val abilityStoneLevel: Int? = null,
    val icon: String? = null,
    val awakenEngravingsPoint: String? = null
)
