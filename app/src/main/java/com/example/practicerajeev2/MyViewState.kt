package com.example.practicerajeev2

sealed class MyViewState {
    object Loading : MyViewState()
    data class DataLoaded(val data: List<DataItem>) : MyViewState()
    data class Error(val message: String) : MyViewState()
}

sealed class MyViewAction {
    object LoadData : MyViewAction()
}
