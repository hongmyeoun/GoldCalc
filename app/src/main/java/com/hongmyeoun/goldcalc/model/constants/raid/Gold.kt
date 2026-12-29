package com.hongmyeoun.goldcalc.model.constants.raid

class Gold {
    class SeeMore {
        object Normal {
            val CATHEDRAL = listOf(4320, 5280)

            val SERCA = listOf(4160, 6080)
            val BELGARDIN = listOf(6400, 9600)

            val EVENT_RAID = listOf(0)
        }

        object Hard {
            val CATHEDRAL = listOf(5120, 7680)

            val SERCA = listOf(5600, 8480)
            val BELGARDIN = listOf(8000, 11840)

            val EVENT_RAID = listOf(0)
        }

        object Solo {
            val SERCA = listOf(4160, 6080)
            val BELGARDIN = listOf(3200, 4800)
        }

        object Nightmare {
            val SERCA = listOf(6720, 10560)
            val BELGARDIN = listOf(9600, 14400)
            val CATHEDRAL = listOf(6400, 9600)

            val EVENT_RAID = listOf(0)
        }
    }

    class Clear {
        object Normal {
            val CATHEDRAL = listOf(0, 0)

            val SERCA = listOf(6500, 9500)
            val BELGARDIN = listOf(20000, 30000)

            val EVENT_RAID = listOf(20000)
        }

        object Hard {
            val CATHEDRAL = listOf(0, 0)

            val SERCA = listOf(17500, 26500)
            val BELGARDIN = listOf(25000, 37000)

            val EVENT_RAID = listOf(50000)
        }

        object Solo {
            val SERCA = listOf(6500, 9500)
            val BELGARDIN = listOf(10000, 15000)
        }

        object Nightmare {
            val SERCA = listOf(21000, 33000)
            val BELGARDIN = listOf(30000, 45000)
            val CATHEDRAL = listOf(0, 0)

            val EVENT_RAID = listOf(50000)
        }
    }
}