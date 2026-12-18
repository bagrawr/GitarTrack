package com.bagas.gitartrack.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bagas.gitartrack.viewmodel.MainViewModel

private data class TabItem(val route: String, val label: String, val emoji: String)

private val tabs = listOf(
    TabItem("home", "Beranda", "🏠"),
    TabItem("chords", "Chord", "🎸"),
    TabItem("songs", "Lagu", "🎵"),
    TabItem("tuner", "Tuner", "🎤"),
    TabItem("report", "Laporan", "📊")
)

@Composable
fun AppNav(vm: MainViewModel = viewModel()) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != null && tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = BgBlack,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Surface1) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(tab.emoji, fontSize = 20.sp) },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedTextColor = Orange,
                                unselectedTextColor = MutedText,
                                indicatorColor = Surface2
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = "splash",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("splash") {
                SplashScreen(onFinished = {
                    val target = if (vm.isLoggedIn) "home" else "login"
                    nav.navigate(target) { popUpTo("splash") { inclusive = true } }
                })
            }
            composable("login") {
                LoginScreen(
                    vm = vm,
                    onLoggedIn = {
                        nav.navigate("home") { popUpTo("login") { inclusive = true } }
                    },
                    onGoRegister = { nav.navigate("register") }
                )
            }
            composable("register") {
                RegisterScreen(
                    vm = vm,
                    onRegistered = {
                        nav.navigate("home") { popUpTo("login") { inclusive = true } }
                    },
                    onBack = { nav.popBackStack() }
                )
            }
            composable("home") {
                HomeScreen(
                    vm = vm,
                    onAddLog = { nav.navigate("log_add") },
                    onProfile = { nav.navigate("profile") }
                )
            }
            composable("log_add") {
                LogScreen(vm = vm, onBack = { nav.popBackStack() })
            }
            composable("chords") {
                ChordsScreen(vm = vm, onOpenChord = { id -> nav.navigate("chord/$id") })
            }
            composable(
                route = "chord/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                ChordDetailScreen(vm = vm, chordId = id, onBack = { nav.popBackStack() })
            }
            composable("songs") {
                SongsScreen(vm = vm, onOpenSong = { id -> nav.navigate("song/$id") })
            }
            composable(
                route = "song/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                SongDetailScreen(vm = vm, songId = id, onBack = { nav.popBackStack() })
            }
            composable("tuner") { TunerScreen() }
            composable("report") { ReportScreen(vm = vm) }
            composable("profile") {
                ProfileScreen(
                    vm = vm,
                    onBack = { nav.popBackStack() },
                    onLogout = {
                        vm.logout()
                        nav.navigate("login") { popUpTo("home") { inclusive = true } }
                    }
                )
            }
        }
    }
}
