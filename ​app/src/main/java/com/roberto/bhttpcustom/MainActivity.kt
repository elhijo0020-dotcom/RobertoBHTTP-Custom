package com.roberto.bhttpcustom

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var etServer: EditText
    private lateinit var etPort: EditText
    private lateinit var etPayload: EditText
    private lateinit var tvStatus: TextView

    private val importLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { leerConfiguracion(it) }
    }

    private val exportLauncher = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri: Uri? ->
        uri?.let { guardarConfiguracion(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val title = TextView(this).apply {
            text = "RobertoBHTTP Custom"
            textSize = 22f
        }

        etServer = EditText(this).apply { hint = "Servidor (ej. 107.170.38.227)" }
        etPort = EditText(this).apply { hint = "Puerto (ej. 80 o 8080)" }
        etPayload = EditText(this).apply { hint = "Payload BHTTP / HCR" }

        val btnImport = Button(this).apply {
            text = "Importar archivo .bhttp"
            setOnClickListener { importLauncher.launch(arrayOf("*/*")) }
        }

        val btnExport = Button(this).apply {
            text = "Exportar archivo .bhttp"
            setOnClickListener { exportLauncher.launch("config.bhttp") }
        }

        tvStatus = TextView(this).apply {
            text = "Estado: Listo"
            textSize = 14f
            setPadding(0, 32, 0, 0)
        }

        layout.addView(title)
        layout.addView(etServer)
        layout.addView(etPort)
        layout.addView(etPayload)
        layout.addView(btnImport)
        layout.addView(btnExport)
        layout.addView(tvStatus)

        setContentView(ScrollView(this).apply { addView(layout) })
    }

    private fun leerConfiguracion(uri: Uri) {
        try {
            val texto = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return
            val json = JSONObject(texto)
            etServer.setText(json.optString("server", ""))
            etPort.setText(json.optString("port", ""))
            etPayload.setText(json.optString("payload", ""))
            tvStatus.text = "Estado: Configuración importada"
        } catch (e: Exception) {
