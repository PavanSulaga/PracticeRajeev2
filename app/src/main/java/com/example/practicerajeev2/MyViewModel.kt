package com.example.practicerajeev2

import androidx.lifecycle.SavedStateHandle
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
class MyViewModel @Inject constructor(
    private val dataRepository: DataRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _viewState = MutableStateFlow<MyViewState>(MyViewState.Loading)
    val viewState: StateFlow<MyViewState> = _viewState.asStateFlow()

    init {
        savedStateHandle.get<String>(KEY_TEXT_INPUT)?.let {
            updateTextInput(it)
        }
    }

    fun dispatch(intent: MyViewAction) {
        when (intent) {
            MyViewAction.LoadData -> loadData()
            is MyViewAction.UpdateTextInput -> updateTextInput(intent.text)
        }
    }

    private fun loadData() {
        _viewState.value = MyViewState.Loading
        viewModelScope.launch {
            try {
                val dataItems = withContext(Dispatchers.IO) {
                    dataRepository.getResult()
                }
                delay(2000)
                _viewState.value = MyViewState.DataLoaded(dataItems, savedStateHandle[KEY_TEXT_INPUT] ?: "")
            } catch (e: Exception) {
                _viewState.value = MyViewState.Error(e.message ?: "Unknown Error")
            }
        }
    }

    private fun updateTextInput(text: String) {
        savedStateHandle[KEY_TEXT_INPUT] = text
        val currentState = _viewState.value
        if (currentState is MyViewState.DataLoaded) {
            _viewState.value = currentState.copy(textInput = text)
        }
    }

    companion object {
        private const val KEY_TEXT_INPUT = "text_input"
    }
}

