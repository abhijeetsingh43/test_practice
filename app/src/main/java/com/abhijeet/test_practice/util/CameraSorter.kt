package com.abhijeet.test_practice.util

import com.abhijeet.test_practice.data.model.TrafficCamera

object CameraSorter {
    val QUADRANT_ORDER: Map<String, Int> = mapOf(
        "NW" to 0,
        "NE" to 1,
        "SW" to 2,
        "SE" to 3
    )
    fun normalizeQuadrant(raw: String): String = raw.split("/").first().trim()

    fun sort(cameras: List<TrafficCamera>): List<TrafficCamera> {
        return cameras.sortedWith(
            compareBy(
                { QUADRANT_ORDER[normalizeQuadrant(it.quadrant)] ?: Int.MAX_VALUE },
                { it.cameraLocation.lowercase() }
            )
        )
    }
}
