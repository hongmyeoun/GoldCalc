package com.hongmyeoun.goldcalc.model.profile.engravings

class SkillEngravingsDetail(private val skillEngravings: SkillEngravingsAndEffects) {
    fun getEngravingsDetail(): List<SkillEngravings> {
        return skillEngravings.effects?.map { effect ->
            SkillEngravings(
                name = effect.name,
                level = effect.level.toString(),
                description = effect.description,
                grade = effect.grade,
                enhanceLevel = effect.enhanceLevel
            )
        } ?: emptyList()
    }
}
