package com.hongmyeoun.goldcalc.model.profile.skills

import com.google.gson.annotations.SerializedName

data class CombatSkills(
    @SerializedName("Name") val name: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("Level") val level: Int,
    @SerializedName("Type") val type: String,
    @SerializedName("IsAwakening") val isAwakening: Boolean,
    @SerializedName("Tripods") val tripods: List<Tripods>,
    @SerializedName("DamageGem") val damageGem: SkillGem?,
    @SerializedName("HasteGem") val hasteGem: SkillGem?,
    @SerializedName("Tooltip") val tooltip: String,
)

data class Tripods(
    @SerializedName("Tier") val tier: Int,
    @SerializedName("Slot") val slot: Int,
    @SerializedName("Name") val name: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("IsSelected") val isSelected: Boolean,
    @SerializedName("Tooltip") val tooltip: String,
)

data class SkillGem(
    @SerializedName("Name") val name: String,
    @SerializedName("Level") val level: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("Grade") val grade: String,
    @SerializedName("Tooltip") val tooltip: String,
)

data class Skills(
    val icon: String,
    val name: String,
    val level: Int,
    val tripods: List<Tripods>,
    val gem: Boolean,
    val damageGem: SkillGem? = null,
    val hasteGem: SkillGem? = null,
)
