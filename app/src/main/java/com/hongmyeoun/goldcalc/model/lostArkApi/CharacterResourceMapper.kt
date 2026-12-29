package com.hongmyeoun.goldcalc.model.lostArkApi

import com.hongmyeoun.goldcalc.model.constants.ClassName
import com.hongmyeoun.goldcalc.model.constants.IllustTransform
import com.hongmyeoun.goldcalc.model.constants.NetworkConfig

object CharacterResourceMapper {
    // 1. 캐릭터 썸네일 URL (.png) -> thumbKey 사용
    fun getCharacterThumbURL(characterClassName: String): String {
        val key = ClassName.find(characterClassName)?.thumbKey ?: ClassName.SPECIALIST_FEMALE.thumbKey
        return "${NetworkConfig.CHARACTER_THUMB}$key${NetworkConfig.END_POINT_PNG}"
    }

    // 2. 캐릭터 앰블렘 URL (.svg) -> emblemKey 사용
    fun getCharacterEmblemURL(characterClassName: String): String {
        val key = ClassName.find(characterClassName)?.emblemKey ?: ClassName.SPECIALIST_FEMALE.emblemKey
        return "${NetworkConfig.CHARACTER_EMBLEM}$key${NetworkConfig.END_POINT_SVG}"
    }

    // 3. 캐릭터 이미지 1 URL (/class_character.webp) -> illustKey 사용
    fun getCharacterIllust1URL(characterClassName: String): String? {
        val key = ClassName.find(characterClassName)?.illustKey ?: return null
        return "${NetworkConfig.CHARCTER_IMAGE}$key${NetworkConfig.CHARACTER_IMAGE_END_POINT_1}"
    }

    // 4. 캐릭터 이미지 2 URL (/@img_detail.png) -> illustKey 사용
    fun getCharacterIllust2URL(characterClassName: String): String? {
        val key = ClassName.find(characterClassName)?.illustKey ?: return null
        return "${NetworkConfig.CHARCTER_IMAGE}$key${NetworkConfig.CHARACTER_IMAGE_END_POINT_2}"
    }

    // CharacterResourceMapper 내부에 추가
    fun getIllustTransform(characterClassName: String, illustMode: Int): IllustTransform {
        val classInfo = ClassName.find(characterClassName) ?: return IllustTransform()
        return when (illustMode) {
            1 -> classInfo.illust1Transform
            2 -> classInfo.illust2Transform
            else -> IllustTransform()
        }
    }

}
