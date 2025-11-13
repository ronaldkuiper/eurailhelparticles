package nl.newlin.eurailhelparticles.core.ui.navigation

import kotlinx.serialization.Serializable

sealed class MainRoutes {

    @Serializable
    data object List: MainRoutes()

    @Serializable
    data class Detail(val articleId: String): MainRoutes()
}