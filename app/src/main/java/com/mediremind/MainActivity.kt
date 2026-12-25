package com.mediremind

import com.mediremind.ui.admin.UsersScreen
import com.mediremind.ui.auth.AuthScreen
import com.mediremind.ui.auth.AuthViewModel
import com.mediremind.ui.crud.CrudScreen
import com.mediremind.ui.crud.menusFor
import com.mediremind.ui.home.HomeScreen
import com.mediremind.ui.report.ReportsScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF00796B), secondaryContainer = Color(0xFFB2DFDB), background = Color(0xFFF4FBF9), surface = Color(0xFFF4FBF9))) { Surface { AppNavigation() } } }
    }
}

@Composable
private fun AppNavigation(vm: AuthViewModel = viewModel()) {
    val session by vm.session.collectAsState(initial = null)
    val nav = rememberNavController()

    LaunchedEffect(session == null) {
        nav.navigate(if (session == null) "login" else "home") { popUpTo(0) }
    }
    NavHost(nav, startDestination = "login") {
        composable("login") { AuthScreen(false, vm) { nav.navigate("register") } }
        composable("register") { AuthScreen(true, vm) { nav.popBackStack() } }
        composable("users") { UsersScreen(onBack = { nav.popBackStack() }) }
        composable("home") {
            session?.let { user -> HomeScreen(user, onOpen = { nav.navigate(it) }, onLogout = { vm.logout() }) }
        }
        composable("laporan") { ReportsScreen(onBack = { nav.popBackStack() }) }
        menusFor("DOKTER").plus(menusFor("PASIEN")).distinctBy { it.path }.forEach { menu ->
            composable(menu.path) {
                val own = menusFor(session?.role.orEmpty()).find { it.path == menu.path }
                own?.let { CrudScreen(it, onBack = { nav.popBackStack() }) }
            }
        }
    }
}
