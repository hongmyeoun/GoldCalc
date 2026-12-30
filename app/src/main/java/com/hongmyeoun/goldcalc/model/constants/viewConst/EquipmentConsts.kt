package com.hongmyeoun.goldcalc.model.constants.viewConst

object EquipmentConsts {
    const val WEAPON = "무기"
    const val HEAD = "투구"
    const val CHEST = "상의"
    const val PANTS = "하의"
    const val GLOVES = "장갑"
    const val SHOULDER = "견갑"
    const val BELT = "허리띠"
    const val BRACER = "완갑"
    val EQUIPMENT_LIST = listOf(WEAPON, HEAD, CHEST, PANTS, GLOVES, SHOULDER, BELT, BRACER, "어깨")

    const val NECKLACE = "목걸이"
    const val EARRINGS = "귀걸이"
    const val RING = "반지"
    const val BRACELET = "팔찌"
    const val ORB = "보주"
    const val SEAL = "인장"
    const val RELIC_ITEM = "성물"
    val ACCESSORY_LIST = listOf(NECKLACE, EARRINGS, RING, BRACELET, ORB, SEAL, RELIC_ITEM)

    const val COMBAT_STAT = "전투 특성"
    const val CRIT = "치명"
    const val SPECIALIZATION = "특화"
    const val DOMINATION = "제압"
    const val SWIFTNESS = "신속"
    const val ENDURANCE = "인내"
    const val EXPERTISE = "숙련"
    const val MASTERY = "기량"
    val COMBAT_STAT_LIST = listOf(CRIT, SPECIALIZATION, DOMINATION, SWIFTNESS, ENDURANCE, EXPERTISE, MASTERY)

    const val DEFAULT_STAT = "기본 특성"
    const val ATTACK_POWER = "공격력"
    const val MAX_LIFE = "최대 생명력"
    val DEFAULT_STAT_LIST = listOf(ATTACK_POWER, MAX_LIFE)

    const val DEAL = "피해"
    const val COOLTIME = "재사용 대기시간"
    const val GRADE_RARE = "희귀"
    const val GRADE_EPIC = "영웅"
    const val GRADE_LEGENDARY = "전설"
    const val GRADE_RELIC = "유물"
    const val GRADE_ANCIENT = "고대"
    const val GRADE_ESTHER = "에스더"

    const val GRIND_ERROR = "연마 효과 없음"
}
