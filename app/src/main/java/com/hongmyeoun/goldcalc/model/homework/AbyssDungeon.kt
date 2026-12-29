package com.hongmyeoun.goldcalc.model.homework

import com.hongmyeoun.goldcalc.model.constants.raid.Gold
import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import com.hongmyeoun.goldcalc.model.roomDB.character.Character

enum class AbyssDungeon(
    val boss: String,
    val seeMoreGold: Map<String, List<Int>>,
    val clearGold: Map<String, List<Int>>
) {
    CATHEDRAL(
        boss = Raid.Name.CATHEDRAL,
        seeMoreGold = mapOf(
            Raid.Difficulty.NORMAL to Gold.SeeMore.Normal.CATHEDRAL,
            Raid.Difficulty.HARD to Gold.SeeMore.Hard.CATHEDRAL,
            Raid.Difficulty.NIGHTMARE to Gold.SeeMore.Nightmare.CATHEDRAL
        ),
        clearGold = mapOf(
            Raid.Difficulty.NORMAL to Gold.Clear.Normal.CATHEDRAL,
            Raid.Difficulty.HARD to Gold.Clear.Hard.CATHEDRAL,
            Raid.Difficulty.NIGHTMARE to Gold.Clear.Nightmare.CATHEDRAL
        )
    );

    fun getBossInfo(mode: String): Pair<List<Int>, List<Int>> {
        val seeMoreGold = seeMoreGold[mode] ?: emptyList()
        val clearGold = clearGold[mode] ?: emptyList()
        return Pair(seeMoreGold, clearGold)
    }
}

class AbyssDungeonModel(character: Character?) {
    val cathedral: Cathedral = if (character != null) {
        Cathedral(character)
    } else {
        Cathedral(null)
    }
}
class Cathedral(character: Character?) {
    val name = AbyssDungeon.CATHEDRAL.boss
    private val seeMoreGold = AbyssDungeon.CATHEDRAL.getBossInfo(Raid.Difficulty.NORMAL).first + AbyssDungeon.CATHEDRAL.getBossInfo(Raid.Difficulty.HARD).first + AbyssDungeon.CATHEDRAL.getBossInfo(Raid.Difficulty.NIGHTMARE).first
    private val clearGold = AbyssDungeon.CATHEDRAL.getBossInfo(Raid.Difficulty.NORMAL).second + AbyssDungeon.CATHEDRAL.getBossInfo(Raid.Difficulty.HARD).second + AbyssDungeon.CATHEDRAL.getBossInfo(Raid.Difficulty.NIGHTMARE).second

    var isChecked = character?.checkList?.abyssDungeon?.get(0)?.isCheck?:false

    private val getOnePhase = character?.checkList?.abyssDungeon?.get(0)?.phases?.get(0)

    private val onePhaseDifficulty = getOnePhase?.difficulty?: Raid.Difficulty.KR_NORMAL
    private val onePhaseIsClear = getOnePhase?.isClear?:false
    private val onePhaseMCheck = getOnePhase?.mCheck?:false

    val onePhase = PhaseInfo(
        difficulty = onePhaseDifficulty,
        isClearCheck = onePhaseIsClear,
        moreCheck = onePhaseMCheck,
        isChecked = isChecked,
        isShadowRaid = true,
        seeMoreGoldN = seeMoreGold[0],
        seeMoreGoldH = seeMoreGold[2],
        seeMoreGoldNM = seeMoreGold[4],
        clearGoldN = clearGold[0],
        clearGoldH = clearGold[2],
        clearGoldNM = clearGold[4]
    )

    private val getTwoPhase = character?.checkList?.abyssDungeon?.get(0)?.phases?.get(1)

    private val twoPhaseDifficulty = getTwoPhase?.difficulty?: Raid.Difficulty.KR_NORMAL
    private val twoPhaseIsClear = getTwoPhase?.isClear?:false
    private val twoPhaseMCheck = getTwoPhase?.mCheck?:false

    val twoPhase = PhaseInfo(
        difficulty = twoPhaseDifficulty,
        isClearCheck = twoPhaseIsClear,
        moreCheck = twoPhaseMCheck,
        isChecked = isChecked,
        isShadowRaid = true,
        seeMoreGoldN = seeMoreGold[1],
        seeMoreGoldH = seeMoreGold[3],
        seeMoreGoldNM = seeMoreGold[5],
        clearGoldN = clearGold[1],
        clearGoldH = clearGold[3],
        clearGoldNM = clearGold[5]
    )

    var totalGold = onePhase.totalGold + twoPhase.totalGold

    fun totalGold() {
        totalGold = onePhase.totalGold + twoPhase.totalGold
    }

    fun onShowChecked() {
        onePhase.onShowChecked()
        twoPhase.onShowChecked()
    }
}
