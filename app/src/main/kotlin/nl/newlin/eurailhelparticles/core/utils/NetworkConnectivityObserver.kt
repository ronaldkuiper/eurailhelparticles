package nl.newlin.eurailhelparticles.core.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NetworkConnectivityObserver(context: Context) : ConnectivityObserver {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _status = MutableStateFlow(ConnectivityObserver.Status.Unavailable)
    override fun observe(): StateFlow<ConnectivityObserver.Status> = _status.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.value = ConnectivityObserver.Status.Available
        }

        override fun onLost(network: Network) {
            _status.value = ConnectivityObserver.Status.Lost
        }

        override fun onLosing(network: Network, maxMsToLive: Int) {
            _status.value = ConnectivityObserver.Status.Losing
        }

        override fun onUnavailable() {
            _status.value = ConnectivityObserver.Status.Unavailable
        }
    }

    init {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)
    }
}
