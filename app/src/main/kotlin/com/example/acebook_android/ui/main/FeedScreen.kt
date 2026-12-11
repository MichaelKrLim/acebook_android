package com.example.acebook_android.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.acebook_android.ApiUtil.Post
import com.example.acebook_android.Login
import com.example.acebook_android.TokenManager
import androidx.compose.foundation.lazy.items


@Composable
fun PostCard(post: Post) {
    Text(post.content ?: "")
}

@Composable
fun FeedScreen(
    navigateTo: (NavKey) -> Unit,
    viewModel: FeedScreenViewModel = viewModel(),
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.checkValidToken { isValid -> if (!isValid) navigateTo(Login) }
    }

    viewModel.getPosts(TokenManager.token ?: "")
    Column() {
        Text("Latest Posts")
        LazyColumn() {
            items(viewModel.posts.value) {post -> PostCard(post)}
        }
    }

}