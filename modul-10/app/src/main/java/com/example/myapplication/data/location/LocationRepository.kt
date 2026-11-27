package com.example.myapplication.data.location

interface LocationRepository {
    suspend fun getCurrentLocation(): Result<DeviceLocation>
}
