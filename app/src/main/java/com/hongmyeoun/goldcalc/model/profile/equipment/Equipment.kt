package com.hongmyeoun.goldcalc.model.profile.equipment

import com.google.gson.annotations.SerializedName

data class Equipment(
    @SerializedName("Type") val type: String,
    @SerializedName("Name") val name: String,
    @SerializedName("Icon") val icon: String,
    @SerializedName("Grade") val grade: String,
    @SerializedName("EnhanceLevel") val enhanceLevel: Int?,
    @SerializedName("EnhanceTier") val enhanceTier: Int?,
    @SerializedName("EnchantLevel") val enchantLevel: Int?,
    @SerializedName("Tooltip") val tooltip: String,
)

interface CharacterItem

data class CharacterEquipment(
  val type: String,
  val grade: String,
  val enhanceLevel: Int?,
  val name: String,
  val itemLevel: String,
  val itemIcon: String,
  val enchantLevelText: String,
  val extraEffect: String,
  val basicEffect: String,
  val enhanceEffect: String,
  val enchantEffect: String
) : CharacterItem

data class CharacterAccessory(
  val type: String,
  val grade: String,
  val name: String,
  val itemIcon: String,
  val itemLevel: String,
  val basicEffect: String,
  val phaseEffect: String,
  val phaseLevelText: String,
  val magicInfusionEffects: List<Triple<String, String, String>>,
  val grindEffectText: String,
  val grindEffectDetail: String,
  val orbEffect: String,
  val orbSeasonText: String,
  val orbParadisePower: String,
  val grindEffect: String?,
  val arkPassivePoint: String?
) : CharacterItem

data class AbilityStone(
  val type: String,
  val grade: String,
  val name: String,
  val itemIcon: String,
  val hpBonus: String,
  val engraving1Lv: Int?,
  val engraving1Op: String,
  val engraving2Lv: Int?,
  val engraving2Op: String,
  val engraving3Lv: Int?,
  val engraving3Op: String,
) : CharacterItem

data class Bracelet(
  val type: String,
  val grade: String,
  val name: String,
  val itemIcon: String,
  val basic: List<Pair<String, String>>,
  val combat: List<Pair<String, String>>
) : CharacterItem
