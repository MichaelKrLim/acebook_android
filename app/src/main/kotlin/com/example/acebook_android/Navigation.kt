package com.example.acebook_android

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.acebook_android.ui.main.FeedScreen
import com.example.acebook_android.ui.main.LoginScreen

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(Login)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider =
            entryProvider {
                entry<Login> {
                    LoginScreen(navigateTo = { navKey -> backStack.add(navKey) })
                }
                entry<Feed> {
                    FeedScreen(navigateTo = {navKey -> backStack.add(navKey)})
                }
            },
    )
}
