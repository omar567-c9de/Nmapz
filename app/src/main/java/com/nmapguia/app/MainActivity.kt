package com.nmapguia.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val fondo = Color.rgb(12, 13, 16)
    private val tarjeta = Color.rgb(27, 29, 34)
    private val azul = Color.rgb(0, 174, 255)
    private val blanco = Color.WHITE
    private val gris = Color.rgb(160, 163, 172)

    private lateinit var contenido: LinearLayout
    private lateinit var titulo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = fondo
        window.navigationBarColor = fondo
        window.decorView.systemUiVisibility = 0

        crearInterfaz()
        mostrarAprender()
    }

    private fun crearInterfaz() {

        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(fondo)
            setPadding(18, 16, 18, 10)
        }

        val encabezado = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 12, 4, 18)
        }

        titulo = TextView(this).apply {
            text = "◉ NMAPZ"
            textSize = 28f
            setTextColor(azul)
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitulo = TextView(this).apply {
            text = "NETWORK ANALYSIS"
            textSize = 11f
            setTextColor(gris)
            letterSpacing = 0.18f
        }

        encabezado.addView(titulo)
        encabezado.addView(subtitulo)

        raiz.addView(encabezado)

        val navegacion = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        agregarBoton(navegacion, "Aprender") {
            mostrarAprender()
        }

        agregarBoton(navegacion, "Comandos") {
            mostrarComandos()
        }

        agregarBoton(navegacion, "Constructor") {
            mostrarConstructor()
        }

        agregarBoton(navegacion, "Resultados") {
            mostrarResultados()
        }

        val scroll = ScrollView(this)

        contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 18, 0, 20)
        }

        scroll.addView(contenido)

        raiz.addView(
            navegacion,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        raiz.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(raiz)
    }

    private fun agregarBoton(
        contenedor: LinearLayout,
        texto: String,
        accion: () -> Unit
    ) {

        val boton = Button(this).apply {
            text = texto
            textSize = 10f
            isAllCaps = false
            setTextColor(blanco)
            setBackgroundColor(tarjeta)
            setOnClickListener { accion() }
        }

        contenedor.addView(
            boton,
            LinearLayout.LayoutParams(
                0,
                52,
                1f
            ).apply {
                setMargins(2, 0, 2, 0)
            }
        )
    }

    private fun agregarTitulo(texto: String) {
        contenido.addView(TextView(this).apply {
            text = texto
            textSize = 23f
            setTextColor(blanco)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 8, 4, 12)
        })
    }

    private fun agregarTarjeta(
        encabezado: String,
        descripcion: String
    ) {

        val caja = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(tarjeta)
            setPadding(16, 16, 16, 16)
        }

        val nombre = TextView(this).apply {
            text = encabezado
            textSize = 17f
            setTextColor(azul)
            typeface = Typeface.DEFAULT_BOLD
        }

        val detalle = TextView(this).apply {
            text = descripcion
            textSize = 14f
            setTextColor(gris)
            setPadding(0, 8, 0, 0)
        }

        caja.addView(nombre)
        caja.addView(detalle)

        contenido.addView(
            caja,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 5, 0, 12)
            }
        )
    }

    private fun mostrarAprender() {
        contenido.removeAllViews()

        agregarTitulo("Centro de aprendizaje")

        agregarTarjeta(
            "¿Qué es Nmap?",
            "Es una herramienta de código abierto utilizada para descubrir dispositivos y analizar servicios de red."
        )

        agregarTarjeta(
            "¿Para qué sirve?",
            "Permite conocer qué dispositivos están disponibles y qué servicios de red ofrecen."
        )

        agregarTarjeta(
            "Estados de los puertos",
            "OPEN: abierto.\nCLOSED: cerrado.\nFILTERED: filtrado por un firewall u otro dispositivo."
        )

        agregarTarjeta(
            "Uso responsable",
            "Analiza únicamente tus propios equipos o redes donde tengas autorización."
        )
    }

    private fun mostrarComandos() {
        contenido.removeAllViews()

        agregarTitulo("Biblioteca de comandos")

        agregarTarjeta(
            "nmap -sV 192.168.1.1",
            "Consulta de servicios y versiones en un dispositivo autorizado."
        )

        agregarTarjeta(
            "nmap -sn 192.168.1.0/24",
            "Descubrimiento de dispositivos en una red propia."
        )

        agregarTarjeta(
            "nmap -p 80,443 192.168.1.1",
            "Consulta de los puertos 80 y 443."
        )
    }

    private fun mostrarConstructor() {
        contenido.removeAllViews()

        agregarTitulo("Constructor")

        agregarTarjeta(
            "Crea tus comandos",
            "En esta sección podrás configurar opciones y guardar tus comandos favoritos."
        )

        agregarTarjeta(
            "Próximamente",
            "Estamos preparando los controles para construir comandos de Nmap."
        )
    }

    private fun mostrarResultados() {
        contenido.removeAllViews()

        agregarTitulo("Resultados")

        agregarTarjeta(
            "Analizador Nmap",
            "Aquí podrás pegar la salida de Nmap y convertirla en tarjetas fáciles de entender."
        )

        agregarTarjeta(
            "Puertos y servicios",
            "Identificación de puertos, servicios, versiones y posibles riesgos."
        )

        agregarTarjeta(
            "Historial",
            "Consulta y administra tus resultados guardados."
        )
    }
} 
