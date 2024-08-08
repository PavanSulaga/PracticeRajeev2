package com.example.practicerajeev2

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val studentViewModel: StudentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainContent()
        }
    }

    @Composable
    fun MainContent() {
        val navController = rememberNavController()

        NavHost(navController = navController, startDestination = "login") {
            composable("login") {
                LoginScreen(onLoginSuccess = {
                    navController.navigate("splash") {
                        popUpTo("login") { inclusive = true }
                    }
                })
            }
            composable("splash") {
                val splashScreenViewModel: SplashScreenViewModel = hiltViewModel()
                val isSplashVisible by splashScreenViewModel.isSplashVisible.collectAsState()
                if (isSplashVisible) {
                    SplashScreen()
                } else {
                    LaunchedEffect(Unit) {
                        navController.navigate("list") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            }
            composable("list") {
                MyFragment(navController)
            }
            composable("detail/{text}",
                arguments = listOf(navArgument("text") { type = NavType.StringType }),
                deepLinks = listOf(
                    navDeepLink { uriPattern = "https://www.example.com/details/{text}" }
                )
            ) { backStackEntry ->
                val text = backStackEntry.arguments?.getString("text")
                DetailFragment(text, studentViewModel)
            }
        }
    }

    @Composable
    fun SplashScreen() {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.primary)
        ) {
            Image(
                modifier = Modifier.size(200.dp),
                painter = painterResource(id = R.drawable.baseline_attach_money_24),
                contentDescription = "Logo",
                colorFilter = ColorFilter.tint(Color.White)
            )
        }
    }
}