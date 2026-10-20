package com.afterlifevault.app.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.afterlifevault.app.data.UserPreferencesRepository
import com.afterlifevault.app.data.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserPreferencesRepository(application.applicationContext)

    val userProfileState: StateFlow<UserProfile> = repository.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val hasProfileState: StateFlow<Boolean> = repository.hasProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun createProfile(
        firstName: String,
        lastName: String,
        rawPassword: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveProfile(firstName, lastName, rawPassword)
            onSuccess()
        }
    }

    suspend fun verifyPassword(inputPassword: String): Boolean {
        return repository.verifyPassword(inputPassword)
    }
}
