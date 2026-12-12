package com.atsushi.soramoyou.data

import kotlin.math.cos

object JmaAreas {

    private data class Office(val code: String, val latitude: Double, val longitude: Double)

    private val offices = listOf(
        Office("011000", 45.42, 141.68),
        Office("012000", 43.77, 142.37),
        Office("013000", 44.02, 144.27),
        Office("014030", 42.92, 143.20),
        Office("014100", 42.98, 144.38),
        Office("015000", 42.32, 140.97),
        Office("016000", 43.06, 141.35),
        Office("017000", 41.77, 140.73),
        Office("020000", 40.82, 140.74),
        Office("030000", 39.70, 141.15),
        Office("040000", 38.27, 140.87),
        Office("050000", 39.72, 140.10),
        Office("060000", 38.24, 140.33),
        Office("070000", 37.75, 140.47),
        Office("080000", 36.34, 140.45),
        Office("090000", 36.57, 139.88),
        Office("100000", 36.39, 139.06),
        Office("110000", 35.86, 139.65),
        Office("120000", 35.61, 140.12),
        Office("130000", 35.69, 139.69),
        Office("140000", 35.45, 139.64),
        Office("150000", 37.90, 139.02),
        Office("160000", 36.70, 137.21),
        Office("170000", 36.59, 136.63),
        Office("180000", 36.07, 136.22),
        Office("190000", 35.66, 138.57),
        Office("200000", 36.65, 138.18),
        Office("210000", 35.39, 136.72),
        Office("220000", 34.98, 138.38),
        Office("230000", 35.18, 136.91),
        Office("240000", 34.73, 136.51),
        Office("250000", 35.00, 135.87),
        Office("260000", 35.02, 135.76),
        Office("270000", 34.69, 135.50),
        Office("280000", 34.69, 135.20),
        Office("290000", 34.69, 135.83),
        Office("300000", 34.23, 135.17),
        Office("310000", 35.50, 134.24),
        Office("320000", 35.47, 133.05),
        Office("330000", 34.66, 133.93),
        Office("340000", 34.40, 132.46),
        Office("350000", 34.19, 131.47),
        Office("360000", 34.07, 134.56),
        Office("370000", 34.34, 134.04),
        Office("380000", 33.84, 132.77),
        Office("390000", 33.56, 133.53),
        Office("400000", 33.61, 130.42),
        Office("410000", 33.25, 130.30),
        Office("420000", 32.74, 129.87),
        Office("430000", 32.79, 130.74),
        Office("440000", 33.24, 131.61),
        Office("450000", 31.91, 131.42),
        Office("460100", 31.56, 130.56),
        Office("460040", 28.38, 129.49),
        Office("471000", 26.21, 127.68),
        Office("472000", 25.85, 131.23),
        Office("473000", 24.80, 125.28),
        Office("474000", 24.34, 124.16)
    )

    fun isInJapan(latitude: Double, longitude: Double): Boolean =
        latitude in 20.0..46.0 && longitude in 122.0..154.0

    fun officeCodeFor(latitude: Double, longitude: Double): String {
        val cosLat = cos(Math.toRadians(latitude))
        var best = offices.first()
        var bestDist = Double.MAX_VALUE
        for (o in offices) {
            val dLat = o.latitude - latitude
            val dLon = (o.longitude - longitude) * cosLat
            val d = dLat * dLat + dLon * dLon
            if (d < bestDist) {
                bestDist = d
                best = o
            }
        }
        return best.code
    }
}
