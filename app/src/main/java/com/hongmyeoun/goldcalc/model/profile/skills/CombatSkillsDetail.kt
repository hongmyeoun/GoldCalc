package com.hongmyeoun.goldcalc.model.profile.skills

class CombatSkillsDetail(private val combatSkills: List<CombatSkills>) {
    fun getSkills(): List<Skills> {
        val skillList = mutableListOf<Skills>()

        for (skill in combatSkills) {
            val hasGem = skill.damageGem != null || skill.hasteGem != null

            val skills = Skills(
                icon = skill.icon,
                name = skill.name,
                level = skill.level,
                tripods = skill.tripods,
                gem = hasGem,
                damageGem = skill.damageGem,
                hasteGem = skill.hasteGem
            )
            skillList.add(skills)
        }

        return skillList
    }
}
