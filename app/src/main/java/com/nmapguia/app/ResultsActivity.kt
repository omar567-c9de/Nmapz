package com.nmapguia.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.view.ViewGroup

class ResultsActivity : Activity() {

    private val fondo = Color.rgb(12, 13, 16)
    private val tarjeta = Color.rgb(27, 29, 34)
    private val azul = Color.rgb(0, 174, 255)
    private val blanco = Color.WHITE
    private val gris = Color.LTGRAY
    private val rojo = Color.rgb(255, 90, 90)
    private val verde = Color.rgb(65, 210, 130)

    private lateinit var entrada: EditText
    private lateinit var resultados: LinearLayout

    private val parser = NmapParser()
    private lateinit var history: HistoryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        history = HistoryManager(this)

        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 20, 18, 18)
            setBackgroundColor(fondo)
        }

        val titulo = TextView(this).apply {
            text = "NMAPZ / RESULTADOS"
            textSize = 23f
            setTextColor(azul)
            setPadding(0, 10, 0, 18)
        }

        entrada = EditText(this).apply {
            hint = "Pega aquí la salida de Nmap..."
            setHintTextColor(gris)
            setTextColor(blanco)
            textSize = 13f
            gravity = Gravity.TOP
            minLines = 7
            setPadding(14, 14, 14, 14)
            setBackgroundColor(tarjeta)
        }

        val analizar = Button(this).apply {
            text = "ANALIZAR RESULTADOS"
            isAllCaps = false
            setTextColor(blanco)
            setBackgroundColor(azul)

            setOnClickListener {
                analizarResultados()
            }
        }

        val borrar = Button(this).apply {
            text = "LIMPIAR"
            isAllCaps = false
            setOnClickListener {
                entrada.text.clear()
                resultados.removeAllViews()
            }
        }

        val scroll = ScrollView(this)

        resultados = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(resultados)

        raiz.addView(titulo)
        raiz.addView(entrada)
        raiz.addView(analizar)
        raiz.addView(borrar)

        raiz.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(raiz)
    }

    private fun analizarResultados() {

        val texto = entrada.text.toString().trim()

        if (texto.isEmpty()) {
            Toast.makeText(
                this,
                "Pega primero una salida de Nmap",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val hosts = parser.parse(texto)

        resultados.removeAllViews()

        if (hosts.isEmpty()) {
            agregarTexto(
                "No se encontraron dispositivos. Comprueba que hayas pegado una salida válida de Nmap."
            )
            return
        }

        history.save(hosts)

        hosts.forEach { host ->

            agregarTitulo(host.ip)

            val estado = if (host.isActive) {
                "ACTIVO"
            } else {
                "NO DISPONIBLE"
            }

            agregarTarjeta(
                "Dispositivo: $estado",
                "Nombre: ${host.hostname.ifEmpty { "No identificado" }}\n" +
                "Sistema operativo: ${host.operatingSystem.ifEmpty { "No identificado" }}\n" +
                "Puertos abiertos: ${host.openPorts}\n" +
                "Puertos cerrados: ${host.closedPorts}\n" +
                "Puertos filtrados: ${host.filteredPorts}"
            )

            host.ports.forEach { port ->

                val color = if (port.isSensitive) rojo else verde

                agregarPuerto(
                    "${port.number}/${port.protocol} · ${port.service}",
                    "Estado: ${port.state}\n" +
                    "Versión: ${port.version.ifEmpty { "No identificada" }}\n" +
                    "${port.description}\n" +
                    if (port.isSensitive) {
                        "ATENCIÓN: revisa si necesitas mantener este servicio expuesto."
                    } else {
                        "Revisa que este servicio esté configurado correctamente."
                    },
                    color
                )
            }
        }

        Toast.makeText(
            this,
            "Análisis completado",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun agregarTitulo(texto: String) {

        resultados.addView(TextView(this).apply {
            text = texto
            textSize = 21f
            setTextColor(azul)
            setPadding(4, 18, 4, 8)
        })
    }

    private fun agregarTexto(texto: String) {

        resultados.addView(TextView(this).apply {
            text = texto
            textSize = 14f
            setTextColor(gris)
            setPadding(8, 15, 8, 15)
        })
    }

    private fun agregarTarjeta(
        titulo: String,
        descripcion: String
    ) {

        val caja = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 15, 15, 15)
            setBackgroundColor(tarjeta)
        }

        caja.addView(TextView(this).apply {
            text = titulo
            textSize = 16f
            setTextColor(blanco)
        })

        caja.addView(TextView(this).apply {
            text = descripcion
            textSize = 13f
            setTextColor(gris)
            setPadding(0, 8, 0, 0)
        })

        resultados.addView(
            caja,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 5, 0, 10)
            }
        )
    }

    private fun agregarPuerto(
        titulo: String,
        descripcion: String,
        color: Int
    ) {

        val caja = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 14, 14, 14)
            setBackgroundColor(tarjeta)
        }

        caja.addView(TextView(this).apply {
            text = titulo
            textSize = 16f
            setTextColor(color)
        })

        caja.addView(TextView(this).apply {
            text = descripcion
            textSize = 13f
            setTextColor(gris)
            setPadding(0, 7, 0, 0)
        })

        resultados.addView(
            caja,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 4, 0, 8)
            }
        )
    }
} 
