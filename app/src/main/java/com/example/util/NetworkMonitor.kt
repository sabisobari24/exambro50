package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.TelephonyManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ConnectionType {
    WIFI,
    CELLULAR,
    ETHERNET,
    OTHER,
    OFFLINE
}

data class NetworkStatus(
    val isConnected: Boolean = false,
    val isValidated: Boolean = false,
    val connectionType: ConnectionType = ConnectionType.OFFLINE,
    val typeLabel: String = "Memeriksa...",
    val signalBars: Int = 0, // 0..4
    val strengthLabel: String = "Offline",
    val detailText: String = "Tidak ada koneksi"
)

class NetworkMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager =
        appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val telephonyManager =
        appContext.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _networkStatus = MutableStateFlow(readCurrentStatus())
    val networkStatus: StateFlow<NetworkStatus> = _networkStatus.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refresh()
        }

        override fun onLost(network: Network) {
            refresh()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            refresh()
        }
    }

    init {
        try {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        } catch (_: Throwable) {
            // Ignore if registration fails on restricted devices
        }

        // Poll signal fluctuations periodically while monitor is active
        scope.launch {
            while (isActive) {
                refresh()
                delay(3000L)
            }
        }
    }

    fun refresh() {
        _networkStatus.value = readCurrentStatus()
    }

    private fun readCurrentStatus(): NetworkStatus {
        val activeNetwork = connectivityManager.activeNetwork
        val capabilities = activeNetwork?.let { connectivityManager.getNetworkCapabilities(it) }

        if (capabilities == null || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return NetworkStatus(
                isConnected = false,
                isValidated = false,
                connectionType = ConnectionType.OFFLINE,
                typeLabel = "Terputus",
                signalBars = 0,
                strengthLabel = "Offline",
                detailText = "Periksa Wi-Fi atau Data Seluler"
            )
        }

        val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val downstreamKbps = capabilities.linkDownstreamBandwidthKbps

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                buildWifiStatus(capabilities, isValidated, downstreamKbps)
            }
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                buildCellularStatus(capabilities, isValidated, downstreamKbps)
            }
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                val speedText = formatBandwidth(downstreamKbps) ?: "Kabel LAN"
                NetworkStatus(
                    isConnected = true,
                    isValidated = isValidated,
                    connectionType = ConnectionType.ETHERNET,
                    typeLabel = "Ethernet",
                    signalBars = 4,
                    strengthLabel = if (isValidated) "Sangat Kuat" else "Terbatas",
                    detailText = speedText
                )
            }
            else -> {
                val bars = barsFromBandwidth(downstreamKbps, isValidated)
                NetworkStatus(
                    isConnected = true,
                    isValidated = isValidated,
                    connectionType = ConnectionType.OTHER,
                    typeLabel = "Jaringan",
                    signalBars = bars,
                    strengthLabel = strengthTextForBars(bars, isValidated),
                    detailText = formatBandwidth(downstreamKbps) ?: "Terhubung"
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun buildWifiStatus(
        capabilities: NetworkCapabilities,
        isValidated: Boolean,
        downstreamKbps: Int
    ): NetworkStatus {
        val transportWifi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            capabilities.transportInfo as? WifiInfo
        } else {
            null
        }
        val legacyWifi = try {
            wifiManager?.connectionInfo
        } catch (_: Throwable) {
            null
        }
        val wifiInfo = transportWifi ?: legacyWifi

        val rawRssi = when {
            wifiInfo != null && wifiInfo.rssi in -126..-1 -> wifiInfo.rssi
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                capabilities.signalStrength != NetworkCapabilities.SIGNAL_STRENGTH_UNSPECIFIED ->
                capabilities.signalStrength
            else -> null
        }

        val bars = when {
            rawRssi != null -> rssiToBars(rawRssi)
            else -> barsFromBandwidth(downstreamKbps, isValidated)
        }.let { if (!isValidated && it > 2) 2 else it }

        val linkSpeedMbps = wifiInfo?.linkSpeed?.takeIf { it > 0 }
        val speedPart = linkSpeedMbps?.let { "$it Mbps" } ?: formatBandwidth(downstreamKbps)
        val rssiPart = rawRssi?.let { "$it dBm" }
        val detail = listOfNotNull(rssiPart, speedPart)
            .joinToString(" • ")
            .ifBlank { if (isValidated) "Wi-Fi Stabil" else "Tanpa Akses Internet" }

        return NetworkStatus(
            isConnected = true,
            isValidated = isValidated,
            connectionType = ConnectionType.WIFI,
            typeLabel = "Wi-Fi",
            signalBars = bars,
            strengthLabel = strengthTextForBars(bars, isValidated),
            detailText = detail
        )
    }

    private fun buildCellularStatus(
        capabilities: NetworkCapabilities,
        isValidated: Boolean,
        downstreamKbps: Int
    ): NetworkStatus {
        val cellLevel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                telephonyManager?.signalStrength?.level?.takeIf { it in 0..4 }
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }

        val capSignal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            capabilities.signalStrength.takeIf { it != NetworkCapabilities.SIGNAL_STRENGTH_UNSPECIFIED }
        } else {
            null
        }

        val bars = when {
            cellLevel != null -> cellLevel.coerceIn(1, 4)
            capSignal != null -> rssiToBars(capSignal)
            else -> barsFromBandwidth(downstreamKbps, isValidated)
        }.let { if (!isValidated && it > 2) 2 else it }

        val speedText = formatBandwidth(downstreamKbps)
            ?: if (isValidated) "Data Seluler Aktif" else "Tanpa Akses Internet"

        return NetworkStatus(
            isConnected = true,
            isValidated = isValidated,
            connectionType = ConnectionType.CELLULAR,
            typeLabel = "Seluler",
            signalBars = bars,
            strengthLabel = strengthTextForBars(bars, isValidated),
            detailText = speedText
        )
    }

    private fun rssiToBars(rssi: Int): Int = when {
        rssi >= -55 -> 4
        rssi >= -67 -> 3
        rssi >= -79 -> 2
        else -> 1
    }

    private fun barsFromBandwidth(kbps: Int, isValidated: Boolean): Int {
        if (!isValidated) return 1
        return when {
            kbps >= 20000 -> 4
            kbps >= 5000 -> 3
            kbps >= 1000 -> 2
            else -> 1
        }
    }

    private fun strengthTextForBars(bars: Int, isValidated: Boolean): String {
        if (!isValidated) return "Terbatas"
        return when (bars) {
            4 -> "Sangat Kuat"
            3 -> "Kuat"
            2 -> "Sedang"
            1 -> "Lemah"
            else -> "Offline"
        }
    }

    private fun formatBandwidth(kbps: Int): String? {
        if (kbps <= 0) return null
        return if (kbps >= 1000) {
            "~${kbps / 1000} Mbps"
        } else {
            "~$kbps Kbps"
        }
    }

    fun release() {
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (_: Throwable) {
        }
        scope.cancel()
    }
}
