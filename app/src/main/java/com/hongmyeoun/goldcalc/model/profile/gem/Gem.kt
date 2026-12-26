package com.hongmyeoun.goldcalc.model.profile.gem

data class Gem(
    val type: String,
    val name: String,
    val grade: String,
    val level: Int,
    val gemIcon: String,
    val skillIcon: String,
    val skill: String,
    val effects: List<String>,
    val option: String
)
