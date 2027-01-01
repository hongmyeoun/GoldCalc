package com.hongmyeoun.goldcalc.model.roomDB.character

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    @TypeConverter
    fun fromCheckList(checkList: CheckList): String {
        return Gson().toJson(checkList)
    }

    @TypeConverter
    fun toCheckList(checkListString: String): CheckList {
        val type = object : TypeToken<CheckList>() {}.type
        return Gson().fromJson(checkListString, type)
    }

    @TypeConverter
    fun fromRaidPhaseInfo(raidPhaseInfo: RaidPhaseInfo): String {
        return Gson().toJson(raidPhaseInfo)
    }

    @TypeConverter
    fun toRaidPhaseInfo(raidPhaseInfoString: String?): RaidPhaseInfo {
        if (raidPhaseInfoString.isNullOrEmpty()) {
            return RaidPhaseInfo()
        }
        return try {
            Gson().fromJson(raidPhaseInfoString, object : TypeToken<RaidPhaseInfo>() {}.type)
        } catch (e: Exception) {
            // 혹시나 파싱 실패 시 디폴트 객체 반환
            RaidPhaseInfo()
        }
    }

    @TypeConverter
    fun fromEtcSetting(value: EtcSetting?): String {
        return Gson().toJson(value ?: EtcSetting())
    }

    @TypeConverter
    fun toEtcSetting(value: String?): EtcSetting {
        if (value.isNullOrEmpty()) return EtcSetting()
        return try {
            Gson().fromJson(value, EtcSetting::class.java) ?: EtcSetting()
        } catch (_: Exception) {
            EtcSetting()
        }
    }
}
