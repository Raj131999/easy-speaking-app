package com.example.ui.ads

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors internet availability via [ConnectivityManager].
 * - Checks immediately on startup.
 * - Re-checks every 1 minute while the app is in the foreground.
 * - Detects reconnection immediately via [ConnectivityManager.NetworkCallback] so the app resumes seamlessly.
 */
class NetworkConnectivityMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val mainHandler = Handler(Looper.getMainLooper())

    private val _isOnline = MutableStateFlow(checkCurrentlyOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    /**
     * Driven by: initial startup check, 1-minute periodic checks, and manual Retry.
     * Immediately flips to `false` (resumes app) the moment internet reconnects.
     */
    private val _showOfflineOverlay = MutableStateFlow(!_isOnline.value)
    val showOfflineOverlay: StateFlow<Boolean> = _showOfflineOverlay.asStateFlow()

    private var callbackRegistered = false
    private var periodicCheckRunning = false

    private val periodicCheckRunnable = object : Runnable {
        override fun run() {
            if (!periodicCheckRunning) return
            val online = checkCurrentlyOnline()
            _isOnline.value = online
            _showOfflineOverlay.value = !online
            mainHandler.postDelayed(this, CHECK_INTERVAL_MS)
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            updateReconnectionState(checkCurrentlyOnline())
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            updateReconnectionState(hasValidatedInternet(networkCapabilities))
        }

        override fun onLost(network: Network) {
            _isOnline.value = checkCurrentlyOnline()
        }

        override fun onUnavailable() {
            _isOnline.value = false
        }
    }

    private fun updateReconnectionState(online: Boolean) {
        _isOnline.value = online
        if (online) {
            // Immediately resume the app as soon as internet comes back
            _showOfflineOverlay.value = false
        }
    }

    fun start() {
        if (!periodicCheckRunning) {
            periodicCheckRunning = true
            mainHandler.removeCallbacks(periodicCheckRunnable)
            mainHandler.postDelayed(periodicCheckRunnable, CHECK_INTERVAL_MS)
        }
        if (callbackRegistered) return
        val cm = connectivityManager ?: return
        try {
            cm.registerDefaultNetworkCallback(networkCallback)
            callbackRegistered = true
        } catch (_: Exception) {
            val online = checkCurrentlyOnline()
            _isOnline.value = online
            if (online) _showOfflineOverlay.value = false
        }
    }

    fun stop() {
        periodicCheckRunning = false
        mainHandler.removeCallbacks(periodicCheckRunnable)
        if (!callbackRegistered) return
        val cm = connectivityManager ?: return
        try {
            cm.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
            // Already unregistered
        } finally {
            callbackRegistered = false
        }
    }

    fun refresh(): Boolean {
        val online = checkCurrentlyOnline()
        _isOnline.value = online
        _showOfflineOverlay.value = !online
        return online
    }

    companion object {
        const val CHECK_INTERVAL_MS = 60_000L // 1 minute
    }

    private fun checkCurrentlyOnline(): Boolean {
        val cm = connectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return hasValidatedInternet(capabilities)
    }

    private fun hasValidatedInternet(capabilities: NetworkCapabilities): Boolean {
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
