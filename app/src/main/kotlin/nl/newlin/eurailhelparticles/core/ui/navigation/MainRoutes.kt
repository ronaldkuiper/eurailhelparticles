package nl.newlin.eurailhelparticles.core.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class MainRoutes {

    @Serializable
    data object List: MainRoutes()

    @Serializable
    data class Detail(val articleId: String, val title: String): MainRoutes()
}