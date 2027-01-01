package com.roberto.bhttpcustom

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Base64
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class MainActivity : Activity() {

    private lateinit var etServer: EditText
    private lateinit var etPort: EditText
    private lateinit var etPayload: EditText
    private lateinit var btnConnect: Button
    private lateinit var tvStatus: TextView
    private lateinit var tvLog: TextView

    private var isConnected = false
    private val REQ_IMPORT = 1001
    private val REQ_EXPORT = 1002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Paleta estilo HTTP Injector / Ultra Custom
        val bgDark = Color.parseColor("#0B0F19")
        val cardDark = Color.parseColor("#161D2E")
        val accentBlue = Color.parseColor("#1E88E5")
        val accentGreen = Color.parseColor("#00E676")
        val accentRed = Color.parseColor("#FF5252")
        val textWhite = Color.parseColor("#FFFFFF")
        val textGray = Color.parseColor("#90A4AE")
        val borderColor = Color.parseColor("#2A354D")

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bgDark)
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 40, 36, 40)
        }

        // --- ENCABEZADO ---
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 28)
        }

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvTitle = TextView(this).apply {
            text = "ROBERTO BHTTP"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accentBlue)
        }

        val tvSubtitle = TextView(this).apply {
            text = "Custom Tunnel • BHTTP / HCR"
            textSize = 12f
            setTextColor(textGray)
        }

        titleBox.addView(tvTitle)
        titleBox.addView(tvSubtitle)

        tvStatus = TextView(this).apply {
            text = "DESCONECTADO"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accentRed)
            setPadding(22, 10, 22, 10)
            background = makeBox(Color.parseColor("#2A1215"), accentRed, 20f)
        }

        header.addView(titleBox)
        header.addView(tvStatus)
        root.addView(header)

        // --- BARRA DE IMPORTAR / EXPORTAR ---
        val fileBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 24)
        }

        val btnImport = Button(this).apply {
            text = "📥 IMPORTAR .BHTTP"
            textSize = 12f
            setTextColor(textWhite)
            background = makeBox(cardDark, accentBlue, 18f)
            layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply {
                setMargins(0, 0, 12, 0)
            }
            setOnClickListener { openImportPicker() }
        }

        val btnExport = Button(this).apply {
            text = "📤 EXPORTAR .BHTTP"
            textSize = 12f
            setTextColor(textWhite)
            background = makeBox(cardDark, borderColor, 18f)
            layoutParams = LinearLayout.LayoutParams(0, 120, 1f).apply {
                setMargins(12, 0, 0, 0)
            }
            setOnClickListener { openExportPicker() }
        }

        fileBar.addView(btnImport)
        fileBar.addView(btnExport)
        root.addView(fileBar)

        // --- TARJETA DE SERVIDOR Y PUERTO ---
        val serverCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 28, 32, 28)
            background = makeBox(cardDark, borderColor, 24f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) }
        }

        serverCard.addView(makeLabel("SERVIDOR (VPS / HOST)", textGray))
        etServer = makeInput("Ej: tu-ip-o-dominio.com", textWhite, textGray, bgDark, borderColor)
        serverCard.addView(etServer)

        serverCard.addView(makeLabel("PUERTO (80 Claro / 8080 Tigo)", textGray, topPad = 20))
        etPort = makeInput("80", textWhite, textGray, bgDark, borderColor).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText("80")
        }
        serverCard.addView(etPort)

        root.addView(serverCard)

        // --- TARJETA DE PAYLOAD ---
        val payloadCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 28, 32, 28)
            background = makeBox(cardDark, borderColor, 24f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 28) }
        }

        payloadCard.addView(makeLabel("PAYLOAD / CABECERA BHTTP", textGray))
        etPayload = makeInput("GET / HTTP/1.1[crlf]Host: [host][crlf][crlf]", textWhite, textGray, bgDark, borderColor).apply {
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
        }
        payloadCard.addView(etPayload)

        root.addView(payloadCard)

        // --- BOTÓN PRINCIPAL CONECTAR ---
        btnConnect = Button(this).apply {
            text = "CONECTAR"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textWhite)
            background = makeBox(accentBlue, accentBlue, 28f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                145
            ).apply { setMargins(0, 0, 0, 28) }
            setOnClickListener { toggleConnection(accentBlue, accentGreen, accentRed) }
        }
        root.addView(btnConnect)

        // --- CONSOLA / REGISTRO (LOG) ---
        val logCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 22, 28, 22)
            background = makeBox(Color.parseColor("#06090F"), borderColor, 20f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        logCard.addView(makeLabel("
