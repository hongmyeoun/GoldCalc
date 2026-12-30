package com.hongmyeoun.goldcalc.model.constants.raid

import com.hongmyeoun.goldcalc.model.constants.raid.Raid
import kotlin.collections.listOf

class Gold {
    class Companion {
        object Cathedral {
            val seeMore = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(4320, 5280),
                Raid.Difficulty.KR_HARD to listOf(5120, 7680),
                Raid.Difficulty.KR_MASTER to listOf(6400, 9600)
            )
            val clear = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(13500, 16500),
                Raid.Difficulty.KR_HARD to listOf(16000, 24000),
                Raid.Difficulty.KR_MASTER to listOf(20000, 30000)
            )
        }

        object Serca {
            val seeMore = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(4320, 5280),
                Raid.Difficulty.KR_HARD to listOf(5280, 8160),
                Raid.Difficulty.KR_MASTER to listOf(6400, 9600)
            )
            val clear = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(13500, 16500),
                Raid.Difficulty.KR_HARD to listOf(16500, 25500),
                Raid.Difficulty.KR_MASTER to listOf(20000, 30000)
            )
        }

        object Belgardin {
            val seeMore = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(5120, 7680),
                Raid.Difficulty.KR_HARD to listOf(6400, 9600),
                Raid.Difficulty.KR_MASTER to listOf(7940, 11900)
            )
            val clear = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(16500, 24000),
                Raid.Difficulty.KR_HARD to listOf(20000, 30000),
                Raid.Difficulty.KR_MASTER to listOf(24800, 37200)
            )
        }

        object EventRaid {
            val seeMore = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(0),
                Raid.Difficulty.KR_HARD to listOf(0),
                Raid.Difficulty.KR_NIGHTMARE to listOf(0)
            )
            val clear = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(20000),
                Raid.Difficulty.KR_HARD to listOf(50000),
                Raid.Difficulty.KR_NIGHTMARE to listOf(50000)
            )
        }
    }

    class Party {
        object Cathedral {
            val seeMore = mapOf(
                Raid.Difficulty.KR_HARD to listOf(5120, 7680),
                Raid.Difficulty.KR_MASTER to listOf(6400, 9600)
            )
            val clearTradeable = mapOf(
                Raid.Difficulty.KR_HARD to listOf(0, 0),
                Raid.Difficulty.MASTER to listOf(0, 0)
            )
            val clearBound = mapOf(
                Raid.Difficulty.KR_HARD to listOf(16000, 24000),
                Raid.Difficulty.KR_MASTER to listOf(20000, 30000)
            )
        }

        object Serca {
            val seeMore = mapOf(
                Raid.Difficulty.KR_HARD to listOf(5280, 8160),
                Raid.Difficulty.KR_MASTER to listOf(6400, 9600),
                Raid.Difficulty.KR_NIGHTMARE to listOf(8190, 12290)
            )
            val clearTradeable = mapOf(
                Raid.Difficulty.KR_HARD to listOf(4125, 6375),
                Raid.Difficulty.KR_MASTER to listOf(10000, 15000),
                Raid.Difficulty.KR_NIGHTMARE to listOf(19200, 28800)
            )
            val clearBound = mapOf(
                Raid.Difficulty.KR_HARD to listOf(12375, 19125),
                Raid.Difficulty.KR_MASTER to listOf(10000, 15000),
                Raid.Difficulty.KR_NIGHTMARE to listOf(6400, 9600)
            )
        }

        object Belgardin {
            val seeMore = mapOf(
                Raid.Difficulty.KR_HARD to listOf(6400, 9600),
                Raid.Difficulty.KR_MASTER to listOf(7940, 11900),
                Raid.Difficulty.KR_NIGHTMARE to listOf(9600, 14400)
            )
            val clearTradeable = mapOf(
                Raid.Difficulty.KR_HARD to listOf(10000, 15000),
                Raid.Difficulty.KR_MASTER to listOf(18600, 27900),
                Raid.Difficulty.KR_NIGHTMARE to listOf(30000, 45000)
            )
            val clearBound = mapOf(
                Raid.Difficulty.KR_HARD to listOf(10000, 15000),
                Raid.Difficulty.KR_MASTER to listOf(6200, 9300),
                Raid.Difficulty.KR_NIGHTMARE to listOf(0, 0)
            )
        }

        object EventRaid {
            val seeMore = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(0),
                Raid.Difficulty.KR_HARD to listOf(0),
                Raid.Difficulty.KR_NIGHTMARE to listOf(0)
            )
            val clearTradeable = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(20000),
                Raid.Difficulty.KR_HARD to listOf(50000),
                Raid.Difficulty.KR_NIGHTMARE to listOf(50000)
            )
            val clearBound = mapOf(
                Raid.Difficulty.KR_NORMAL to listOf(0),
                Raid.Difficulty.KR_HARD to listOf(0),
                Raid.Difficulty.KR_NIGHTMARE to listOf(0)
            )
        }
    }
}
