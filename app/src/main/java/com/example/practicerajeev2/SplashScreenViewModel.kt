package com.example.practicerajeev2

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashScreenViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _isSplashVisible = MutableStateFlow(savedStateHandle[KEY_SPLASH_VISIBLE] ?: true)
    val isSplashVisible: StateFlow<Boolean> = _isSplashVisible

    init {
        viewModelScope.launch {
            delay(SPLASH_SCREEN_DURATION)
            _isSplashVisible.value = false
            savedStateHandle[KEY_SPLASH_VISIBLE] = false
        }
    }
    companion object {
        private const val SPLASH_SCREEN_DURATION = 2000L // 2 seconds
        private const val KEY_SPLASH_VISIBLE = "splash_visible"
    }
}