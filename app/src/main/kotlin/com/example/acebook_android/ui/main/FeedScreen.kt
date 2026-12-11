package com.example.acebook_android.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.acebook_android.ApiUtil


@Composable
fun AuthorCard(author: ApiUtil.Author) {
    Row() {
        AsyncImage(
            model = author.avatar,
            contentDescription = "${author.username}'s profile picture",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.size(30.dp).padding(start = 0.dp, end = 8.dp).clip(RoundedCornerShape(12.dp))
        )

        author?.username?.let { Text(it) }
    }
}

@Composable
fun PostCard(post: Post) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical=6.dp),
        shape= RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
        Row(Modifier.padding(8.dp).fillMaxWidth()) {
            Column(Modifier.padding(start = 10.dp).fillMaxWidth()) {
                if (post.author != null) {
                    AuthorCard(post.author)

                }

                Text(post.content ?: "")

                if (post.imageUrl != null) {
                    AsyncImage(
                        model = ApiUtil.API_URL + post.imageUrl,
                        contentDescription = ("Image posted by " + post.author?.username),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    )
                }

            }
        }
    }


}

@Composable
fun FeedScreen(
    navigateTo: (NavKey) -> Unit,
    viewModel: FeedScreenViewModel = viewModel(),
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.checkValidToken { isValid -> if (!isValid) navigateTo(Login) }

        viewModel.getPosts(TokenManager.token ?: "")
    }


    Column() {
        Text("Latest Posts")
        LazyColumn() {
            items(viewModel.posts.value) {post -> PostCard(post)}
        }
    }

}