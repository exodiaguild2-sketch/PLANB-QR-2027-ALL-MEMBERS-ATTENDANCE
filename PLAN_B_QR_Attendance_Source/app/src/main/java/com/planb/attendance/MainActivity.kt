package com.planb.attendance

import android.app.Activity
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.integration.android.IntentIntegrator
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val client = OkHttpClient()
    // Paste your deployed Google Apps Script Web App URL here.
    private val endpoint = "PASTE_YOUR_GOOGLE_APPS_SCRIPT_WEB_APP_URL_HERE"
    private lateinit var nameInput: EditText
    private lateinit var status: TextView
    private lateinit var qrPreview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            setBackgroundColor(Color.rgb(12, 20, 16))
        }
        fun label(text: String, size: Float = 18f) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(Color.WHITE)
        }
        root.addView(label("PLAN B", 30f))
        root.addView(label("QR ATTENDANCE SYSTEM", 14f))
        nameInput = EditText(this).apply {
            hint = "Buong pangalan ng member"
            setHintTextColor(Color.LTGRAY); setTextColor(Color.WHITE)
        }
        root.addView(nameInput)
        val register = Button(this).apply { text = "REGISTER MEMBER + GENERATE QR" }
        root.addView(register)
        qrPreview = ImageView(this).apply { adjustViewBounds = true }
        root.addView(qrPreview, LinearLayout.LayoutParams(320, 320).apply { gravity = Gravity.CENTER })
        val scan = Button(this).apply { text = "SCAN QR — RECORD ATTENDANCE" }
        root.addView(scan)
        status = label("I-set up muna ang Google Sheets connection.", 14f)
        root.addView(status)
        setContentView(ScrollView(this).apply { addView(root) })

        register.setOnClickListener { registerMember() }
        scan.setOnClickListener {
            IntentIntegrator(this).apply {
                setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
                setPrompt("I-scan ang PLAN B member QR code")
                setBeepEnabled(true); setOrientationLocked(false)
            }.initiateScan()
        }
    }

    private fun registerMember() {
        val name = nameInput.text.toString().trim()
        if (name.isBlank()) { status.text = "Ilagay muna ang pangalan."; return }
        val id = "PB-" + UUID.randomUUID().toString().substring(0, 8).uppercase(Locale.ROOT)
        val payload = JSONObject().put("action", "register")
            .put("memberId", id).put("name", name).put("organization", "PLAN B")
        post(payload) { ok, message ->
            runOnUiThread {
                if (ok) {
                    status.text = "Registered: $name\nMember ID: $id\nI-save o i-print ang QR code."
                    qrPreview.setImageBitmap(makeQr("PLANB|$id"))
                } else status.text = "Hindi na-save: $message"
            }
        }
    }

    private fun makeQr(value: String): Bitmap {
        val matrix = MultiFormatWriter().encode(value, BarcodeFormat.QR_CODE, 700, 700)
        val bmp = Bitmap.createBitmap(700, 700, Bitmap.Config.RGB_565)
        for (x in 0 until 700) for (y in 0 until 700)
            bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        return bmp
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null) {
            val raw = result.contents
            if (raw == null) { status.text = "Kinansela ang scan."; return }
            if (!raw.startsWith("PLANB|")) { status.text = "Hindi valid na PLAN B QR."; return }
            val id = raw.removePrefix("PLANB|")
            val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val payload = JSONObject().put("action", "attendance").put("memberId", id)
                .put("organization", "PLAN B").put("deviceTime", now)
            post(payload) { ok, message ->
                runOnUiThread { status.text = if (ok) "ATTENDANCE RECORDED\n$id\n$now" else "Hindi na-record: $message" }
            }
        } else super.onActivityResult(requestCode, resultCode, data)
    }

    private fun post(json: JSONObject, callback: (Boolean, String) -> Unit) {
        if (endpoint.startsWith("PASTE_")) { callback(false, "Ilagay muna ang Apps Script URL sa MainActivity.kt."); return }
        val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder().url(endpoint).post(body).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = callback(false, e.message ?: "Network error")
            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val text = it.body?.string() ?: ""
                    try {
                        val obj = JSONObject(text)
                        callback(it.isSuccessful && obj.optBoolean("success"), obj.optString("message", text))
                    } catch (_: Exception) { callback(false, "Hindi maintindihan ang server response: $text") }
                }
            }
        })
    }
}
