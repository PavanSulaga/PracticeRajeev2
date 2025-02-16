package com.example.practicerajeev2

import retrofit2.http.GET

interface APIInterface {
    @GET("photos")
    suspend fun getPhotos(): List<DataItem>
}