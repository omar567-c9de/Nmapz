package com.nmapguia.app

class NmapParser {

    fun parse(output: String): List<HostInfo> {

        val hosts = mutableListOf<HostInfo>()

        val blocks = Regex(
            "(?m)^Nmap scan report for (.+)$"
        ).findAll(output)

        val matches = blocks.toList()

        for (i in matches.indices) {

            val current = matches[i]
            val start = current.range.first
            val end = if (i + 1 < matches.size) {
                matches[i + 1].range.first
            } else {
                output.length
            }

            val block = output.substring(start, end)
            val target = current.groupValues[1].trim()

            val ip = Regex(
                """(?:\d{1,3}\.){3}\d{1,3}"""
            ).find(target)?.value ?: target

            val hostname = if (target.contains(" (")) {
                target.substringBefore(" (")
            } else {
                ""
            }

            val active = !block.contains(
                "Host seems down",
                ignoreCase = true
            )

            val ports = mutableListOf<PortInfo>()

            val portRegex = Regex(
                """^(\d+)/(tcp|udp)\s+(open|closed|filtered|open\|filtered)\s+(\S+)(?:\s+(.*))?$"""
            )

            for (line in block.lines()) {

                val match = portRegex.find(line.trim()) ?: continue

                val number = match.groupValues[1].toIntOrNull()
                    ?: continue

                val protocol = match.groupValues[2]
                val state = match.groupValues[3]
                val service = match.groupValues[4]
                val version = match.groupValues[5].trim()

                ports.add(
                    PortInfo(
                        number = number,
                        protocol = protocol,
                        state = state,
                        service = service,
                        version = version,
                        description = describeService(service),
                        isSensitive = isSensitive(number, service)
                    )
                )
            }

            val os = Regex(
                """(?m)^OS details:\s*(.+)$"""
            ).find(block)?.groupValues?.get(1) ?: ""

            hosts.add(
                HostInfo(
                    ip = ip,
                    hostname = hostname,
                    isActive = active,
                    operatingSystem = os,
                    ports = ports
                )
            )
        }

        return hosts
    }

    private fun describeService(service: String): String {

        return when (service.lowercase()) {

            "ssh" ->
                "Acceso remoto seguro a equipos."

            "http" ->
                "Servicio web que utiliza HTTP."

            "https" ->
                "Servicio web con conexión cifrada."

            "ftp" ->
                "Transferencia de archivos. Puede transmitir datos sin cifrar."

            "telnet" ->
                "Acceso remoto antiguo que no cifra la comunicación."

            "smb" ->
                "Compartición de archivos e impresoras en red."

            "rdp" ->
                "Escritorio remoto de Windows."

            "domain" ->
                "Servicio DNS para resolver nombres de dominio."

            "mysql" ->
                "Sistema de gestión de bases de datos MySQL."

            "ms-sql-s" ->
                "Servicio de base de datos Microsoft SQL Server."

            "postgresql" ->
                "Sistema de gestión de bases de datos PostgreSQL."

            "vnc" ->
                "Acceso remoto mediante interfaz gráfica."

            else ->
                "Servicio de red identificado como $service."
        }
    }

    private fun isSensitive(
        port: Int,
        service: String
    ): Boolean {

        val sensitivePorts = setOf(
            21, 23, 135, 139, 445,
            1433, 1521, 3306, 3389,
            5432, 5900, 6379, 27017
        )

        val sensitiveServices = setOf(
            "ftp",
            "telnet",
            "smb",
            "ms-sql-s",
            "mysql",
            "postgresql",
            "vnc",
            "redis",
            "mongodb"
        )

        return port in sensitivePorts ||
            service.lowercase() in sensitiveServices
    }
} 
