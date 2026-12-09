package com.nmapguia.app

data class PortInfo(
    val number: Int,
    val protocol: String,
    val state: String,
    val service: String,
    val version: String = "",
    val description: String = "",
    val isSensitive: Boolean = false
)

data class HostInfo(
    val ip: String,
    val hostname: String = "",
    val isActive: Boolean = true,
    val operatingSystem: String = "",
    val ports: List<PortInfo> = emptyList()
) {
    val openPorts: Int
        get() = ports.count { it.state == "open" }

    val closedPorts: Int
        get() = ports.count { it.state == "closed" }

    val filteredPorts: Int
        get() = ports.count { it.state == "filtered" }
} 
