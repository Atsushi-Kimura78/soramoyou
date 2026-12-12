package com.atsushi.soramoyou.data

object WeatherCodes {

    private fun dayNight(base: String, isDay: Boolean): String =
        base + if (isDay) "-day" else "-night"

    fun iconNameForWmo(code: Int, isDay: Boolean): String = when (code) {
        0 -> dayNight("clear", isDay)
        1, 2 -> dayNight("partly-cloudy", isDay)
        3 -> "overcast"
        45, 48 -> "fog"
        51, 53, 55 -> "drizzle"
        56, 57 -> "sleet"
        61, 63, 65 -> "rain"
        66, 67 -> "sleet"
        71, 73, 75, 77 -> "snow"
        80, 81, 82 -> "rain"
        85, 86 -> "snow"
        95 -> "thunderstorms"
        96, 99 -> "hail"
        else -> "cloudy"
    }

    fun textForWmo(code: Int): String = when (code) {
        0 -> "快晴"
        1 -> "晴れ"
        2 -> "一部くもり"
        3 -> "くもり"
        45 -> "霧"
        48 -> "着氷性の霧"
        51 -> "弱い霧雨"
        53 -> "霧雨"
        55 -> "強い霧雨"
        56 -> "弱い着氷性の霧雨"
        57 -> "強い着氷性の霧雨"
        61 -> "弱い雨"
        63 -> "雨"
        65 -> "強い雨"
        66 -> "弱い着氷性の雨"
        67 -> "強い着氷性の雨"
        71 -> "弱い雪"
        73 -> "雪"
        75 -> "強い雪"
        77 -> "霧雪"
        80 -> "弱いにわか雨"
        81 -> "にわか雨"
        82 -> "激しいにわか雨"
        85 -> "弱いにわか雪"
        86 -> "強いにわか雪"
        95 -> "雷雨"
        96 -> "雷雨（小さい雹）"
        99 -> "雷雨（大きい雹）"
        else -> "不明"
    }

    private val jmaTexts: Map<Int, String> = mapOf(
        100 to "晴れ", 101 to "晴れ時々くもり", 102 to "晴れ一時雨", 103 to "晴れ時々雨",
        104 to "晴れ一時雪", 105 to "晴れ時々雪", 106 to "晴れ一時雨か雪", 107 to "晴れ時々雨か雪",
        108 to "晴れ一時雨か雷雨", 110 to "晴れのち時々くもり", 111 to "晴れのちくもり",
        112 to "晴れのち一時雨", 113 to "晴れのち時々雨", 114 to "晴れのち雨",
        115 to "晴れのち一時雪", 116 to "晴れのち時々雪", 117 to "晴れのち雪",
        118 to "晴れのち雨か雪", 119 to "晴れのち雨か雷雨", 120 to "晴れ朝夕一時雨",
        121 to "晴れ朝の内一時雨", 122 to "晴れ夕方一時雨", 123 to "晴れ山沿い雷雨",
        124 to "晴れ山沿い雪", 125 to "晴れ午後は雷雨", 126 to "晴れ昼頃から雨",
        127 to "晴れ夕方から雨", 128 to "晴れ夜は雨", 130 to "朝の内霧後晴れ",
        131 to "晴れ明け方霧", 132 to "晴れ朝夕くもり", 140 to "晴れ時々雨で雷を伴う",
        160 to "晴れ一時雪か雨", 170 to "晴れ時々雪か雨", 181 to "晴れのち雪か雨",
        200 to "くもり", 201 to "くもり時々晴れ", 202 to "くもり一時雨", 203 to "くもり時々雨",
        204 to "くもり一時雪", 205 to "くもり時々雪", 206 to "くもり一時雨か雪",
        207 to "くもり時々雨か雪", 208 to "くもり一時雨か雷雨", 209 to "霧",
        210 to "くもりのち時々晴れ", 211 to "くもりのち晴れ", 212 to "くもりのち一時雨",
        213 to "くもりのち時々雨", 214 to "くもりのち雨", 215 to "くもりのち一時雪",
        216 to "くもりのち時々雪", 217 to "くもりのち雪", 218 to "くもりのち雨か雪",
        219 to "くもりのち雨か雷雨", 220 to "くもり朝夕一時雨", 221 to "くもり朝の内一時雨",
        222 to "くもり夕方一時雨", 223 to "くもり日中時々晴れ", 224 to "くもり昼頃から雨",
        225 to "くもり夕方から雨", 226 to "くもり夜は雨", 228 to "くもり昼頃から雪",
        229 to "くもり夕方から雪", 230 to "くもり夜は雪", 231 to "くもり海上海岸は霧か霧雨",
        240 to "くもり時々雨で雷を伴う", 250 to "くもり時々雪で雷を伴う",
        260 to "くもり一時雪か雨", 270 to "くもり時々雪か雨", 281 to "くもりのち雪か雨",
        300 to "雨", 301 to "雨時々晴れ", 302 to "雨時々止む", 303 to "雨時々雪",
        304 to "雨か雪", 306 to "大雨", 308 to "雨で暴風を伴う", 309 to "雨一時雪",
        311 to "雨のち晴れ", 313 to "雨のちくもり", 314 to "雨のち時々雪", 315 to "雨のち雪",
        316 to "雨か雪のち晴れ", 317 to "雨か雪のちくもり", 320 to "朝の内雨のち晴れ",
        321 to "朝の内雨のちくもり", 322 to "雨朝晩一時雪", 323 to "雨昼頃から晴れ",
        324 to "雨夕方から晴れ", 325 to "雨夜は晴れ", 326 to "雨夕方から雪", 327 to "雨夜は雪",
        328 to "雨一時強く降る", 329 to "雨一時みぞれ", 340 to "雪か雨", 350 to "雨で雷を伴う",
        361 to "雪か雨のち晴れ", 371 to "雪か雨のちくもり",
        400 to "雪", 401 to "雪時々晴れ", 402 to "雪時々止む", 403 to "雪時々雨",
        405 to "大雪", 406 to "風雪強い", 407 to "暴風雪", 409 to "雪一時雨",
        411 to "雪のち晴れ", 413 to "雪のちくもり", 414 to "雪のち雨",
        420 to "朝の内雪のち晴れ", 421 to "朝の内雪のちくもり", 422 to "雪昼頃から雨",
        423 to "雪夕方から雨", 425 to "雪一時強く降る", 426 to "雪のちみぞれ",
        427 to "雪一時みぞれ", 450 to "雪で雷を伴う"
    )

    private val jmaThunder = setOf(108, 119, 123, 125, 140, 208, 219, 240, 250, 350, 450)
    private val jmaSleet = setOf(
        106, 107, 118, 160, 170, 181, 206, 207, 218, 260, 270, 281,
        303, 304, 309, 314, 315, 316, 317, 322, 326, 327, 329, 340, 361, 371,
        403, 409, 414, 422, 423, 426, 427
    )
    private val jmaFog = setOf(209, 231)
    private val jmaRain1 = setOf(102, 103, 112, 113, 114, 120, 121, 122, 126, 127, 128)
    private val jmaSnow1 = setOf(104, 105, 115, 116, 117, 124)
    private val jmaPartly1 = setOf(101, 110, 111, 130, 131, 132)
    private val jmaRain2 = setOf(202, 203, 212, 213, 214, 220, 221, 222, 224, 225, 226)
    private val jmaSnow2 = setOf(204, 205, 215, 216, 217, 228, 229, 230)
    private val jmaPartly2 = setOf(201, 210, 211, 223)

    fun iconNameForJma(code: Int, isDay: Boolean): String {
        if (code in jmaThunder) return "thunderstorms"
        if (code in jmaSleet) return "sleet"
        if (code in jmaFog) return "fog"
        return when (code / 100) {
            1 -> when {
                code == 100 -> dayNight("clear", isDay)
                code in jmaRain1 -> "rain"
                code in jmaSnow1 -> "snow"
                else -> dayNight("partly-cloudy", isDay)
            }
            2 -> when {
                code in jmaRain2 -> "rain"
                code in jmaSnow2 -> "snow"
                code in jmaPartly2 -> dayNight("partly-cloudy", isDay)
                code == 200 -> "overcast"
                else -> "cloudy"
            }
            3 -> if (code == 308) "wind" else "rain"
            4 -> "snow"
            else -> "cloudy"
        }
    }

    fun textForJma(code: Int): String = jmaTexts[code] ?: when (code / 100) {
        1 -> "晴れ"
        2 -> "くもり"
        3 -> "雨"
        4 -> "雪"
        else -> "不明"
    }
}
