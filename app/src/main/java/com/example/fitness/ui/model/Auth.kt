package com.example.fitness.ui.model

import com.example.fitness.model.User

sealed class AuthState{
    object Idle: AuthState()
    object Loading: AuthState()
    data class SignUpSuccess(val userId: String): AuthState()
    data class LoginSuccess(val userId: String): AuthState()
    object LoggedOut: AuthState()
    data class Error(val message: String): AuthState()
}

sealed class AuthResult{
    data class Success(val user: User): AuthResult()
    data class Error(val message: String): AuthResult()

    object  LoggedOut : AuthResult()
    object  Loading: AuthResult()
}