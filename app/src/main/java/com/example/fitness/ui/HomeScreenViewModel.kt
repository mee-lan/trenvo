package com.example.fitness.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitness.data.UserRepository
import com.example.fitness.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

//private val HomeScreenViewModel.repository: Any

@HiltViewModel
open class HomeScreenViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {


    // ViewModel implementation
    private val _user= MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    fun loadUser(userId: String) {
        viewModelScope.launch {
            val fetchedUser = repository.getUser()
            _user.value = fetchedUser
        }
        Log.d("REPO", "getUser: ${user.value?.email}")

    }

}