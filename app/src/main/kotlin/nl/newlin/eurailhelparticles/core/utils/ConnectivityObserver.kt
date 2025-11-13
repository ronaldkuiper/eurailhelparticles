package nl.newlin.eurailhelparticles.core.utils

import kotlinx.coroutines.flow.StateFlow

interface ConnectivityObserver {
    fun observe(): StateFlow<Status>

    enum class Status {
        Available,
        Unavailable,
        Losing,
        Lost
    }
}
