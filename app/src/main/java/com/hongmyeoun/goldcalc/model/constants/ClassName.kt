package com.hongmyeoun.goldcalc.model.constants

data class IllustTransform(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
)

enum class ClassName(
    val root: RootClass,
    val koName: String,
    val thumbKey: String,
    val emblemKey: String,
    val illustKey: String? = null,
    val isBaseClass: Boolean = false,
    val illust1Transform: IllustTransform = IllustTransform(),
    val illust2Transform: IllustTransform = IllustTransform()
) {
    // 전사 (남)
    WARRIOR_MALE(RootClass.WARRIOR, "전사(남)", "warrior", "warrior", isBaseClass = true),
    DESTROYER(RootClass.WARRIOR, "디스트로이어", "destroyer", "destroyer", "destroyer"),
    WARLORD(
        RootClass.WARRIOR, "워로드", "warlord", "warlord", "warlord",
        illust1Transform = IllustTransform(scale = 1.5f, offsetY = 24f) // 너무 위에 있음
    ),
    BERSERKER(RootClass.WARRIOR, "버서커", "berserker", "berserker", "berserker"),
    HOLYKNIGHT(RootClass.WARRIOR, "홀리나이트", "holyknight", "holyknight", "holyknight"),

    // 전사 (여)
    WARRIOR_FEMALE(RootClass.WARRIOR, "전사(여)", "warrior_female", "warrior_female", isBaseClass = true),
    SLAYER(
        RootClass.WARRIOR, "슬레이어", "berserker_female", "slayer", "slayer",
        illust1Transform = IllustTransform(scale = 1.3f, offsetY = 24f) // 너무 위에 있음
    ),
    VALKYRIE(
        RootClass.WARRIOR, "발키리", "holyknight_female", "valkyrie", "valkyrie",
        illust1Transform = IllustTransform(scale = 1.5f, offsetY = 24f) // 너무 위에 있음
    ),

    // 무도가 (남)
    FIGHTER_MALE(RootClass.FIGHTER, "무도가(남)", "fighter_male", "fighter_male", isBaseClass = true),
    STRIKER(RootClass.FIGHTER, "스트라이커", "battle_master_male", "striker", "striker"),
    BREAKER(RootClass.FIGHTER, "브레이커", "infighter_male", "breaker", "breaker"),

    // 무도가 (여)
    FIGHTER_FEMALE(RootClass.FIGHTER, "무도가(여)", "fighter", "fighter", isBaseClass = true),
    BATTLE_MASTER(
        RootClass.FIGHTER, "배틀마스터", "battle_master", "battlemaster", "battlemaster",
        illust1Transform = IllustTransform(scale = 1.5f) // 너무 작음
    ),
    INFIGHTER(
        RootClass.FIGHTER, "인파이터", "infighter", "infighter", "infighter",
        illust1Transform = IllustTransform(scale = 1.5f) // 너무 작음
    ),
    SOUL_MASTER(
        RootClass.FIGHTER, "기공사", "force_master", "soulmaster", "soulmaster",
        illust1Transform = IllustTransform(scale = 1.5f) // 너무 작음
    ),
    LANCE_MASTER(RootClass.FIGHTER, "창술사", "lance_master", "lancemaster", "lancemaster"),

    // 헌터 (남)
    HUNTER_MALE(RootClass.HUNTER, "헌터(남)", "hunter", "hunter", isBaseClass = true),
    DEVILHUNTER(
        RootClass.HUNTER, "데빌헌터", "devil_hunter", "devilhunter", "devilhunter",
        illust1Transform = IllustTransform(scale = 1.5f, offsetY = 24f) // 너무 위에 있음
    ),
    BLASTER(
        RootClass.HUNTER, "블래스터", "blaster", "blaster", "blaster",
        illust1Transform = IllustTransform(scale = 1.5f, offsetY = 24f) // 너무 위에 있음
    ),
    HAWKEYE(RootClass.HUNTER, "호크아이", "hawk_eye", "hawkeye", "hawkeye"),
    SCOUTER(
        RootClass.HUNTER, "스카우터", "scouter", "scouter", "scouter",
        illust2Transform = IllustTransform(offsetX = 84f) // 너무 좌측에 있음
    ),

    // 헌터 (여)
    HUNTER_FEMALE(RootClass.HUNTER, "헌터(여)", "hunter_female", "hunter_female", isBaseClass = true),
    GUNSLINGER(RootClass.HUNTER, "건슬링어", "devil_hunter_female", "gunslinger", "gunslinger"),
    TRACER(RootClass.HUNTER, "트레이서", "hawk_eye_female", "tracer", "tracer"),

    // 마법사
    MAGICIAN(RootClass.MAGICIAN, "마법사", "magician", "magician", isBaseClass = true),
    BARD(
        RootClass.MAGICIAN, "바드", "bard", "bard", "bard",
        illust1Transform = IllustTransform(scale = 1.5f) // 너무 작음
    ),
    SUMMONER(RootClass.MAGICIAN, "서머너", "summoner", "summoner", "summoner"),
    ARCANA(
        RootClass.MAGICIAN, "아르카나", "arcana", "arcana", "arcana",
        illust1Transform = IllustTransform(scale = 1.5f, offsetY = 24f) // 너무 작음
    ),
    SORCERESS(RootClass.MAGICIAN, "소서리스", "elemental_master", "elementalmaster", "sorceress"),

    // 암살자
    DELAIN(RootClass.DELAIN, "암살자", "delain", "assassin", isBaseClass = true),
    BLADE(RootClass.DELAIN, "블레이드", "blade", "blade", "blade"),
    DEMONIC(RootClass.DELAIN, "데모닉", "demonic", "demonic", "demonic"),
    REAPER(
        RootClass.DELAIN, "리퍼", "reaper", "reaper", "reaper",
        illust2Transform = IllustTransform(offsetX = 84f) // 너무 좌측에 있음
    ),
    SOUL_EATER(RootClass.DELAIN, "소울이터", "soul_eater", "souleater", "souleater"),

    // 스페셜리스트 (남)
    SPECIALIST_MALE(RootClass.SPECIALIST, "스페셜리스트(남)", "specialist_male", "specialist_male", isBaseClass = true),
    DIMENSION(RootClass.SPECIALIST, "차원술사", "dimension_master", "dimension_master", "dimensionmaster"),

    // 스페셜리스트 (여)
    SPECIALIST_FEMALE(RootClass.SPECIALIST, "스페셜리스트(여)", "specialist", "specialist", isBaseClass = true),
    ARTIST(RootClass.SPECIALIST, "도화가", "yinyangshi", "artist", "artist"),
    AEROMANCER(RootClass.SPECIALIST, "기상술사", "weather_artist", "aeromancer", "aeromancer"),
    ALCHEMIST(RootClass.SPECIALIST, "환수사", "alchemist", "wildsoul", "wildsoul"),

    // 가디언나이트
    GUARDIAN_KNIGHT(RootClass.GUARDIAN_KNIGHT, "가디언나이트", "dragon_knight", "dragon_knight", "guardianknight");

    enum class RootClass {
        WARRIOR, FIGHTER, HUNTER, MAGICIAN, DELAIN, SPECIALIST, GUARDIAN_KNIGHT
    }

    companion object {
        private val lookupMap: Map<String, ClassName> = buildMap {
            for (item in ClassName.entries) {
                put(item.koName.normalize(), item)
                put(item.thumbKey.normalize(), item)
                put(item.emblemKey.normalize(), item)
                item.illustKey?.let { put(it.normalize(), item) }
            }
            put("스페셜리스트", SPECIALIST_FEMALE)
        }

        val CHARACTER_LIST: List<String> = entries.map { it.koName }

        fun find(name: String): ClassName? = lookupMap[name.normalize()]

        private fun String.normalize(): String = this.trim().lowercase()
    }
}