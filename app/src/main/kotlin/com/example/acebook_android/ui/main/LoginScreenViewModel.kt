package com.example.acebook_android.ui.main

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acebook_android.ApiUtil
import com.example.acebook_android.TokenManager
import com.example.acebook_android.api
import com.example.acebook_android.tryAndLogCall
import kotlinx.coroutines.launch

class LoginScreenViewModel : ViewModel() {
    val email = mutableStateOf("")
    val password = mutableStateOf("")
    val isLoading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    fun checkValidToken(afterWith: (Boolean) -> Unit) {
        viewModelScope.launch {
            afterWith(TokenManager.tokenOrNull() != null)
        }
    }

    fun login(onSuccess: () -> Unit) {
        if (isLoading.value) return
        errorMessage.value = null
        isLoading.value = true
        viewModelScope.launch {
            val creds = ApiUtil.AuthenticationCredentials(email.value.trim(), password.value)
            val response = tryAndLogCall { api.login(creds) }
            isLoading.value = false
            if (response?.token != null) {
                TokenManager.token = response.token
                onSuccess()
            } else {
                errorMessage.value =
                    response?.message ?: "Login failed. Please check your credentials."
            }
        }
    }
}
