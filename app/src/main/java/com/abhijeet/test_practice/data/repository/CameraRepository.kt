package com.abhijeet.test_practice.data.repository

import com.abhijeet.test_practice.data.api.RetrofitInstance
import com.abhijeet.test_practice.data.model.TrafficCamera

class CameraRepository {

    private val api = RetrofitInstance.api
    suspend fun getCameras(): Result<List<TrafficCamera>> {
        return try {
            val cameras = api.getCameras()
            Result.success(cameras)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
