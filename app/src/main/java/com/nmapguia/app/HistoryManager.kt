package com.nmapguia.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class HistoryManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "nmapz_history",
        Context.MODE_PRIVATE
    )

    fun save(hosts: List<HostInfo>) {

        val history = getRawHistory()

        val entry = JSONObject().apply {
            put("date", System.currentTimeMillis())

            val devices = JSONArray()

            hosts.forEach { host ->

                val device = JSONObject().apply {
                    put("ip", host.ip)
                    put("hostname", host.hostname)
                    put("active", host.isActive)
                    put("os", host.operatingSystem)

                    val portsArray = JSONArray()

                    host.ports.forEach { port ->

                        portsArray.put(
                            JSONObject().apply {
                                put("number", port.number)
                                put("protocol", port.protocol)
                                put("state", port.state)
                                put("service", port.service)
                                put("version", port.version)
                                put("description", port.description)
                                put("sensitive", port.isSensitive)
                            }
                        )
                    }

                    put("ports", portsArray)
                }

                devices.put(device)
            }

            put("hosts", devices)
        }

        history.put(entry)

        preferences.edit()
            .putString("history", history.toString())
            .apply()
    }

    fun getHistory(): List<List<HostInfo>> {

        val history = getRawHistory()
        val results = mutableListOf<List<HostInfo>>()

        for (i in history.length() - 1 downTo 0) {

            val entry = history.optJSONObject(i) ?: continue
            val devices = entry.optJSONArray("hosts")
                ?: continue

            val hosts = mutableListOf<HostInfo>()

            for (j in 0 until devices.length()) {

                val device = devices.optJSONObject(j)
                    ?: continue

                val portsArray = device.optJSONArray("ports")
                    ?: JSONArray()

                val ports = mutableListOf<PortInfo>()

                for (k in 0 until portsArray.length()) {

                    val port = portsArray.optJSONObject(k)
                        ?: continue

                    ports.add(
                        PortInfo(
                            number = port.optInt("number"),
                            protocol = port.optString("protocol"),
                            state = port.optString("state"),
                            service = port.optString("service"),
                            version = port.optString("version"),
                            description = port.optString("description"),
                            isSensitive = port.optBoolean("sensitive")
                        )
                    )
                }

                hosts.add(
                    HostInfo(
                        ip = device.optString("ip"),
                        hostname = device.optString("hostname"),
                        isActive = device.optBoolean("active"),
                        operatingSystem = device.optString("os"),
                        ports = ports
                    )
                )
            }

            results.add(hosts)
        }

        return results
    }

    fun deleteHistory() {
        preferences.edit()
            .remove("history")
            .apply()
    }

    fun deleteEntry(index: Int) {

        val history = getRawHistory()

        val realIndex = history.length() - 1 - index

        if (realIndex in 0 until history.length()) {
            history.remove(realIndex)

            preferences.edit()
                .putString("history", history.toString())
                .apply()
        }
    }

    private fun getRawHistory(): JSONArray {

        val saved = preferences.getString("history", null)

        return try {
            if (saved.isNullOrEmpty()) JSONArray()
            else JSONArray(saved)
        } catch (e: Exception) {
            JSONArray()
        }
    }
} 
