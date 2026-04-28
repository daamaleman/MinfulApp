package ni.edu.uam.mindfulapp.navigation

import android.app.Application
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Scaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ni.edu.uam.mindfulapp.components.BottomNavBar
import ni.edu.uam.mindfulapp.screens.DetailScreen
import ni.edu.uam.mindfulapp.screens.HomeScreen
import ni.edu.uam.mindfulapp.screens.auth.LoginScreen
import ni.edu.uam.mindfulapp.screens.auth.RegisterScreen
import ni.edu.uam.mindfulapp.screens.ProfileScreen
import ni.edu.uam.mindfulapp.ui.theme.DarkBg
import ni.edu.uam.mindfulapp.ui.theme.Purple500
import ni.edu.uam.mindfulapp.ui.theme.TextMuted
import ni.edu.uam.mindfulapp.ui.theme.TextPrimary
import ni.edu.uam.mindfulapp.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Detail : Screen("detail/{sessionId}") {
        fun createRoute(sessionId: String) = "detail/$sessionId"
    }
    object Profile : Screen("profile")
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.factory(application))
    val authState by authViewModel.uiState.collectAsState()

    when {
        authState.isCheckingSession -> LoadingScreen()
        authState.isLoggedIn -> MainNavigation(
            currentUserName = authState.currentUser?.name.orEmpty(),
            currentAvatarPath = authState.currentUser?.avatarPath,
            currentUser = authState.currentUser,
            onLogout = authViewModel::logout,
            onUpdateProfile = authViewModel::updateProfile
        )
        else -> AuthNavigation(
            state = authState,
            onLogin = authViewModel::login,
            onRegister = authViewModel::register
        )
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = Purple500)
            Text(text = "Restaurando sesión local…", color = TextPrimary)
            Text(text = "Mindful", color = TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AuthNavigation(
    state: ni.edu.uam.mindfulapp.viewmodel.AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, android.net.Uri?) -> Unit
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = Modifier.fillMaxSize(),
        enterTransition = {
            fadeIn(tween(250)) + slideInHorizontally(
                animationSpec = tween(250),
                initialOffsetX = { fullWidth -> fullWidth }
            )
        },
        exitTransition = {
            fadeOut(tween(250)) + slideOutHorizontally(
                animationSpec = tween(250),
                targetOffsetX = { fullWidth -> -fullWidth }
            )
        },
        popEnterTransition = {
            fadeIn(tween(250)) + slideInHorizontally(
                animationSpec = tween(250),
                initialOffsetX = { fullWidth -> -fullWidth }
            )
        },
        popExitTransition = {
            fadeOut(tween(250)) + slideOutHorizontally(
                animationSpec = tween(250),
                targetOffsetX = { fullWidth -> fullWidth }
            )
        }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                state = state,
                onLogin = onLogin,
                onOpenRegister = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                state = state,
                onRegister = onRegister,
                onBackToLogin = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun MainNavigation(
    currentUserName: String,
    currentAvatarPath: String?,
    currentUser: ni.edu.uam.mindfulapp.model.UserAccount?,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String, String, String, android.net.Uri?, (Boolean) -> Unit) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute?.startsWith("detail/") != true

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBg,
        contentColor = TextPrimary,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    navController = navController,
                    currentRoute = currentRoute
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                fadeIn(tween(300)) + slideInHorizontally(
                    animationSpec = tween(300),
                    initialOffsetX = { fullWidth -> fullWidth }
                )
            },
            exitTransition = {
                fadeOut(tween(300)) + slideOutHorizontally(
                    animationSpec = tween(300),
                    targetOffsetX = { fullWidth -> -fullWidth }
                )
            },
            popEnterTransition = {
                fadeIn(tween(300)) + slideInHorizontally(
                    animationSpec = tween(300),
                    initialOffsetX = { fullWidth -> -fullWidth }
                )
            },
            popExitTransition = {
                fadeOut(tween(300)) + slideOutHorizontally(
                    animationSpec = tween(300),
                    targetOffsetX = { fullWidth -> fullWidth }
                )
            }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    navController = navController,
                    currentUserName = currentUserName,
                    currentAvatarPath = currentAvatarPath
                )
            }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
            ) { entry ->
                DetailScreen(
                    navController = navController,
                    sessionId = entry.arguments?.getString("sessionId").orEmpty()
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    navController = navController,
                    currentUser = currentUser,
                    onLogout = onLogout,
                    onSaveProfile = onUpdateProfile
                )
            }
        }
    }
}



