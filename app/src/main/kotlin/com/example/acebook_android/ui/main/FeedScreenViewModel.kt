package com.example.acebook_android.ui.main

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.acebook_android.ApiUtil
import com.example.acebook_android.ApiUtil.Posts
import com.example.acebook_android.TokenManager
import com.example.acebook_android.api
import com.example.acebook_android.tryAndLogCall
import kotlinx.coroutines.launch

class FeedScreenViewModel : ViewModel(){
    var posts =  mutableStateOf<Posts>(Posts())

    fun checkValidToken(afterWith: (Boolean) -> Unit) {
        viewModelScope.launch {
            afterWith(TokenManager.tokenOrNull() != null)
        }
    }

    fun getPosts(token: String) {
        viewModelScope.launch {
            val response: ApiUtil.Posts? = tryAndLogCall { api.getPosts("Bearer $token") }

            if (response != null) {
                posts.value = response
            }

        }
    }
}