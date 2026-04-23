package com.abhijeet.test_practice.data.api

import com.abhijeet.test_practice.data.model.TrafficCamera
import retrofit2.http.GET
import retrofit2.http.Query

interface CalgaryApiService {

    /**
     * Fetches all traffic camera records.
     *
     * The default limit of 300 is safely above the current dataset size (~170 cameras)
     * and avoids the Socrata default cap of 1000 on unpaginated responses.
     */
    @GET("resource/k7p9-kppz.json")
    suspend fun getCameras(
        @Query("\$limit") limit: Int = 300
    ): List<TrafficCamera>
}
