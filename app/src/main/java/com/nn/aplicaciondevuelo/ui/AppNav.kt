package com.nn.aplicaciondevuelo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nn.aplicaciondevuelo.data.FlightRepository
import com.nn.aplicaciondevuelo.ui.navigation.Routes
import com.nn.aplicaciondevuelo.ui.screens.DetailScreen
import com.nn.aplicaciondevuelo.ui.screens.FlightFormScreen
import com.nn.aplicaciondevuelo.ui.screens.FlightListScreen
import com.nn.aplicaciondevuelo.ui.vm.FlightFormViewModel
import com.nn.aplicaciondevuelo.ui.vm.FlightListViewModel

@Composable
fun AppNav(repo: FlightRepository) {
    val nav = rememberNavController()
    val listVm = remember { FlightListViewModel(repo) }
    val formVm = remember { FlightFormViewModel(repo) }

    NavHost(navController = nav, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            FlightListScreen(
                vm = listVm,
                onAdd = { nav.navigate(Routes.FORM_CREATE) },
                onOpen = { id -> nav.navigate("detail/$id") }
            )
        }
        composable(Routes.FORM_CREATE) {
            formVm.reset()
            FlightFormScreen(vm = formVm, onDone = { nav.popBackStack() })
        }
        composable(route = Routes.FORM_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            formVm.load(id)
            FlightFormScreen(vm = formVm, onDone = { nav.popBackStack() })
        }
        composable(route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            DetailScreen(id = id, repo = repo, onEdit = { nav.navigate("form/$id") })
        }
    }
}
