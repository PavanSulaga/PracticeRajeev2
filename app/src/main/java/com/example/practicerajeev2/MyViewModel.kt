package com.example.practicerajeev2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MyViewModel @Inject constructor(private val dataRepository: DataRepository) : ViewModel() {

    private val _viewState = MutableStateFlow<MyViewState>(MyViewState.Loading)
    val viewState: StateFlow<MyViewState> = _viewState.asStateFlow()

    fun dispatch(intent: MyViewAction) {
        when (intent) {
            MyViewAction.LoadData -> loadData()
        }
    }

    private fun loadData() {
        _viewState.value = MyViewState.Loading
        viewModelScope.launch {
            try {
                val dataItems = withContext(Dispatchers.IO) {
                    dataRepository.getResult()
                }
                delay(1000)
                _viewState.value = MyViewState.DataLoaded(dataItems)
            } catch (e: Exception) {
                _viewState.value = MyViewState.Error(e.message ?: "Unknown Error")
            }
        }
    }
}

