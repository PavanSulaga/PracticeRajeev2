package com.example.practicerajeev2

data class StateItem(
    val stateName: String,
    val capitalName: String,
    val progress: Float // 0f..1f
)

data class CountryItem(
    val countryName: String,
    val states: List<StateItem>,
    val isExpanded: Boolean = false
)