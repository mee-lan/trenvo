package com.example.fitness.ui.model

sealed class ScreenState {
    object Loading: ScreenState()
    object Idle: ScreenState()
    data class Error(val message: String): ScreenState()
}