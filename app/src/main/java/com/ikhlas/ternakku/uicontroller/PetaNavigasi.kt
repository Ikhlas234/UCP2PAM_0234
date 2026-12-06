package com.ikhlas.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ikhlas.ternakku.repositori.AplikasiTernak
import com.ikhlas.ternakku.uicontroller.route.DestinasiDetail
import com.ikhlas.ternakku.uicontroller.route.DestinasiEdit
import com.ikhlas.ternakku.uicontroller.route.DestinasiEntry
import com.ikhlas.ternakku.uicontroller.route.DestinasiHome
import com.ikhlas.ternakku.uicontroller.route.DestinasiLogin
import com.ikhlas.ternakku.uicontroller.route.DestinasiRegister
import com.ikhlas.ternakku.uicontroller.view.DetailScreen
import com.ikhlas.ternakku.uicontroller.view.EntryHewanScreen
import com.ikhlas.ternakku.uicontroller.view.HomeScreen
import com.ikhlas.ternakku.uicontroller.view.ItemEditScreen
import com.ikhlas.ternakku.uicontroller.view.LoginScreen
import com.ikhlas.ternakku.uicontroller.view.RegisterScreen

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    // Jika token masih tersimpan, langsung ke Home. Jika belum, ke Login.
    val context = LocalContext.current
    val startDestination = remember {
        val aplikasi = context.applicationContext as AplikasiTernak
        if (aplikasi.container.tokenManager.sudahLogin()) DestinasiHome.route else DestinasiLogin.route
    }
    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSukses = {
                    // Hapus halaman login dari back stack agar tombol back tidak kembali ke login
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onDaftarClick = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSukses = { navController.popBackStack() },
                navigateBack = { navController.popBackStack() }
            )
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                onDetailClick = { idHewan ->
                    navController.navigate("${DestinasiDetail.route}/$idHewan")
                },
                onLogout = {
                    // Bersihkan seluruh back stack lalu buka halaman login
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })
        ) {
            DetailScreen(
                navigateToEditItem = { idHewan ->
                    navController.navigate("${DestinasiEdit.route}/$idHewan")
                },
                navigateBack = { navController.navigateUp() }
            )
        }
        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })
        ) {
            ItemEditScreen(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
