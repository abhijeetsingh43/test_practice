package com.abhijeet.test_practice.data.model

import com.google.gson.annotations.SerializedName

/**
 * Represents a single traffic camera entry from the Calgary Open Data API.
 *
 * API endpoint: https://data.calgary.ca/resource/k7p9-kppz.json
 *
 * Note: Some cameras sit on quadrant boundaries and report composite values
 * such as "NW/NE". The sorting utility normalises these by taking the first
 * token (e.g. "NW/NE" → "NW").
 */
data class TrafficCamera(
    @SerializedName("camera_location") val cameraLocation: String,
    @SerializedName("quadrant") val quadrant: String,
    @SerializedName("camera_url") val cameraUrl: CameraUrl,
    @SerializedName("point") val point: GeoPoint?
)

data class CameraUrl(
    @SerializedName("url") val url: String,
    @SerializedName("description") val description: String?
)

data class GeoPoint(
    @SerializedName("type") val type: String,
    @SerializedName("coordinates") val coordinates: List<Double>
)
