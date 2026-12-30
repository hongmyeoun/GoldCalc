package com.hongmyeoun.goldcalc.model.constants.raid

class Raid {
    object Name {
        const val ABYSS_DUNGEON = "어비스"
        const val CATHEDRAL = "지평의 성당"
        const val SHADOW = "그림자"
        const val SHADOW_RAID = "그림자 레이드"
        const val SERCA = "세르카"
        const val BELGARDIN = "벨가르딘"

        const val EVENT = "이벤트"
        const val EVENT_RAID = "카제로스 : 익스트림"

        const val ETC = "기타"

        val RAID_LIST = listOf(SHADOW, ABYSS_DUNGEON, EVENT, ETC)
    }

    object Difficulty {
        const val NORMAL = "normal"
        const val HARD = "hard"
        const val SOLO = "solo"
        const val NIGHTMARE = "nightmare"
        const val MASTER = "master"

        const val KR_NORMAL = "노말"
        const val KR_HARD = "하드"
        const val KR_SOLO = "솔로잉"
        const val KR_NIGHTMARE = "나이트메어"
        const val KR_MASTER = "마스터"
    }
}