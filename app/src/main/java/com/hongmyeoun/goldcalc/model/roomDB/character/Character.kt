package com.hongmyeoun.goldcalc.model.roomDB.character

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.hongmyeoun.goldcalc.model.constants.raid.Raid

@Entity
data class Character(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo("name") val name: String = "",
    @ColumnInfo("itemLevel") val itemLevel: String = "",
    @ColumnInfo("combatPower") val combatPower: String = "",
    @ColumnInfo("className") val className: String = "",
    @ColumnInfo("serverName") val serverName: String = "",
    @ColumnInfo("weeklyGold") val weeklyGold: Int = 0,
    @ColumnInfo("boundWeeklyGold") val boundWeeklyGold: Int = 0,
    @ColumnInfo("plusGold") val plusGold: String = "0",
    @ColumnInfo("minusGold") val minusGold: String = "0",
    @ColumnInfo("boundPlusGold") val boundPlusGold: String = "0",
    @ColumnInfo("boundMinusGold") val boundMinusGold: String = "0",
    @ColumnInfo("goldCheck") val goldCheck: Boolean = false,
    @ColumnInfo("earnGold") val earnGold: Int = 0,
    @ColumnInfo("boundEarnGold") val boundEarnGold: Int = 0,

    @ColumnInfo("guildName") val guildName: String? = null,
    @ColumnInfo("title") val title: String? = null,
    @ColumnInfo("characterLevel") val characterLevel: Int = 0,
    @ColumnInfo("expeditionLevel") val expeditionLevel: Int = 0,
    @ColumnInfo("pvpGradeName") val pvpGradeName: String = "",
    @ColumnInfo("townLevel") val townLevel: Int? = null,
    @ColumnInfo("townName") val townName: String = "",
    @ColumnInfo("characterImage") val characterImage: String? = null,

    @ColumnInfo("avatarImage") var avatarImage: Int = 0, // 0: 아바타, 1: 일러스트1, 2: 일러스트2

    @ColumnInfo("checkList") val checkList: CheckList = CheckList(),
    @ColumnInfo("raidPhaseInfo") val raidPhaseInfo: RaidPhaseInfo = RaidPhaseInfo(),

    @ColumnInfo("etcSetting") val etcSetting: EtcSetting = EtcSetting()
)

data class RaidPhaseInfo(
    @ColumnInfo("eventPhase") val eventPhase: Int = 0,
    @ColumnInfo("eventTotalGold") val eventTotalGold: Int = 0,

    @ColumnInfo("sercaPhase") val sercaPhase: Int = 0,
    @ColumnInfo("sercaTotalGold") val sercaTotalGold: Int = 0,

    @ColumnInfo("belgardinPhase") val belgardinPhase: Int = 0,
    @ColumnInfo("belgardinTotalGold") val belgardinTotalGold: Int = 0,

    @ColumnInfo("cathedralPhase") val cathedralPhase: Int = 0,
    @ColumnInfo("cathedralTotalGold") val cathedralTotalGold: Int = 0
)


data class CheckList(
    @ColumnInfo("AbyssDungeon") val abyssDungeon: List<RaidList> = listOf(
        RaidList(
            name = Raid.Name.CATHEDRAL,
            phases = listOf(Phase(), Phase())
        )
    ),
    @ColumnInfo("Shadow") val shadow: List<RaidList> = listOf(
        RaidList(
            name = Raid.Name.SERCA,
            phases = listOf(Phase(), Phase())
        ),
        RaidList(
            name = Raid.Name.BELGARDIN,
            phases = listOf(Phase(), Phase())
        )
    ),
    @ColumnInfo("Event") val event: List<RaidList> = listOf(
        RaidList(
            name = Raid.Name.EVENT_RAID,
            phases = listOf(Phase())
        )
    )
)

data class RaidList(
    val name: String,
    val phases: List<Phase> = listOf(
        Phase(difficulty = Raid.Difficulty.KR_NORMAL, isClear = false, mCheck = false)
    ),
    @ColumnInfo("isCheck") val isCheck: Boolean = true,
    @ColumnInfo("isCompanionMode") val isCompanionMode: Boolean = true,
    @ColumnInfo("isGoldCheck") val isGoldCheck: Boolean = false,
)

data class Phase(
    @ColumnInfo("difficulty") val difficulty: String = Raid.Difficulty.KR_NORMAL,
    @ColumnInfo("isClear") val isClear: Boolean = false,
    @ColumnInfo("mCheck") val mCheck: Boolean = false,
    @ColumnInfo("isBoundSeeMore") val isBoundSeeMore: Boolean = true,
)

data class EtcSetting(
    val guardianStage: Int = 0,
    val isGuardianCheck: Boolean = false,
    val isGuardianCleared: Boolean = false,
    val adventureDays: Int = 0,
    val worldBossTier: Int = 1,
    val isWorldBossChecked: Boolean = false,
    val lifeDays: Int = 0,
    val customEnergyStr: String = "",
    val salesMode: String = "직접",
    val selectedRecipeName: String? = null,
    val isPlusGoldCleared: Boolean = false,
    val isMinusGoldCleared: Boolean = false,
    val isBoundPlusGoldCleared: Boolean = false,
    val isBoundMinusGoldCleared: Boolean = false
)


