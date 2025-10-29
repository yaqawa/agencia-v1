package com.nn.aplicaciondevuelo.ui.navigation

sealed class Screen(val route: String) {
    data object List : Screen("list")
    data object Form : Screen("form")
    data class Detail(val id: Long) : Screen("detail/{id}") {
        companion object { fun route(id: Long) = "detail/$id" }
    }
}