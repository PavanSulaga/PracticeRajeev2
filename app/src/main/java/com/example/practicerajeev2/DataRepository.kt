package com.example.practicerajeev2

import javax.inject.Inject

class DataRepository @Inject constructor(
    private val apiInterface: APIInterface
) {
    suspend fun getResult(): List<DataItem> = apiInterface.getPhotos()
}