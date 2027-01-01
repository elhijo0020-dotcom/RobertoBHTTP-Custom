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

        logCard.addView(makeLabel("REGISTRO (LOG)", textGray))
        tvLog = TextView(this).apply {
            text = "[INFO] RobertoBHTTP-Custom iniciado correctamente."
            textSize = 12f
            setTextColor(accentGreen)
            typeface = Typeface.MONOSPACE
            setPadding(0, 12, 0, 0)
        }
        logCard.addView(tvLog)
        root.addView(logCard)

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun makeBox(fillColor: Int, strokeColor: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            setStroke(3, strokeColor)
            cornerRadius = radius
        }
    }

    private fun makeLabel(text: String, color: Int, topPad: Int = 0): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            setPadding(0, topPad, 0, 8)
        }
    }

    private fun makeInput(hint: String, textColor: Int, hintColor: Int, bgColor: Int, borderColor: Int): EditText {
        return EditText(this).apply {
            this.hint = hint
            setTextColor(textColor)
            setHintTextColor(hintColor)
            textSize = 14f
            setPadding(24, 20, 24, 20)
            background = makeBox(bgColor, borderColor, 16f)
        }
    }

    private fun appendLog(msg: String) {
        val current = tvLog.text.toString()
        tvLog.text = "$current\n$msg"
    }

    private fun toggleConnection(accentBlue: Int, accentGreen: Int, accentRed: Int) {
        isConnected = !isConnected
        if (isConnected) {
            val server = etServer.text.toString().trim()
            val port = etPort.text.toString().trim()
            if (server.isEmpty()) {
                appendLog("[ERROR] Ingresa un servidor antes de conectar.")
                isConnected = false
                return
            }
            tvStatus.text = "CONECTADO"
            tvStatus.setTextColor(accentGreen)
            tvStatus.background = makeBox(Color.parseColor("#0B2A1A"), accentGreen, 20f)
            btnConnect.text = "DESCONECTAR"
            btnConnect.background = makeBox(accentRed, accentRed, 28f)
            appendLog("[OK] Conectando a $server:$port ...")
        } else {
            tvStatus.text = "DESCONECTADO"
            tvStatus.setTextColor(accentRed)
            tvStatus.background = makeBox(Color.parseColor("#2A1215"), accentRed, 20f)
            btnConnect.text = "CONECTAR"
            btnConnect.background = makeBox(accentBlue, accentBlue, 28f)
            appendLog("[INFO] Conexión detenida.")
        }
    }

    private fun openImportPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, REQ_IMPORT)
    }

    private fun openExportPicker() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_TITLE, "config.bhttp")
        }
        startActivityForResult(intent, REQ_EXPORT)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data?.data == null) return
        val uri: Uri = data.data!!

        try {
            if (requestCode == REQ_IMPORT) {
                val inputStream = contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8))
                val encoded = reader.readText().trim()
                reader.close()

                val decoded = String(Base64.decode(encoded, Base64.DEFAULT), StandardCharsets.UTF_8)
                val json = JSONObject(decoded)
                etServer.setText(json.optString("server", ""))
                etPort.setText(json.optString("port", "80"))
                etPayload.setText(json.optString("payload", ""))
                appendLog("[OK] Configuración .bhttp importada.")
            } else if (requestCode == REQ_EXPORT) {
                val json = JSONObject().apply {
                    put("server", etServer.text.toString().trim())
                    put("port", etPort.text.toString().trim())
                    put("payload", etPayload.text.toString())
                }
                val encoded = Base64.encodeToString(
                    json.toString().toByteArray(StandardCharsets.UTF_8),
                    Base64.NO_WRAP
                )
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(encoded.toByteArray(StandardCharsets.UTF_8))
                }
                appendLog("[OK] Configuración exportada como .bhttp.")
            }
        } catch (e: Exception) {
            appendLog("[ERROR] Archivo inválido: ${e.message}")
        }
    }
}
