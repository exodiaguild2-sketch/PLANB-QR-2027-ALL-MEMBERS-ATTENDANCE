
package com.planb.attendance

import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var scanButton: Button

    private val APPS_SCRIPT_URL =
        "ILAGAY_DITO_ANG_GOOGLE_APPS_SCRIPT_URL"

    private val client = OkHttpClient()

    private val barcodeLauncher =
        registerForActivityResult(ScanContract()) { result ->
            if (result.contents == null) {
                statusText.text = "Scan cancelled"
            } else {
                processQRCode(result.contents)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 40, 40, 40)
            setBackgroundColor(Color.rgb(16, 16, 16))
        }

        val titleText = TextView(this).apply {
            text = "PLAN B"
            textSize = 36f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitleText = TextView(this).apply {
            text = "QR ATTENDANCE SYSTEM"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        scanButton = Button(this).apply {
            text = "SCAN MEMBER QR CODE"
        }

        statusText = TextView(this).apply {
            text = "Ready to scan"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        mainLayout.addView(titleText)
        mainLayout.addView(subtitleText)

        mainLayout.addView(
            scanButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                150
            ).apply {
                topMargin = 60
            }
        )

        mainLayout.addView(
            statusText,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 30
            }
        )

        setContentView(mainLayout)

        scanButton.setOnClickListener {
            val options = ScanOptions()
            options.setPrompt("Scan PLAN B Member QR Code")
            options.setBeepEnabled(true)
            options.setOrientationLocked(true)
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            barcodeLauncher.launch(options)
        }
    }

    private fun processQRCode(qrCode: String) {
        val parts = qrCode.split("|")

        if (parts.size != 3 ||
            parts[0] != "PLANB" ||
            parts[1] != "MEMBER"
        ) {
            statusText.text = "INVALID QR CODE"
            return
        }

        val memberId = parts[2]
        statusText.text = "Checking member $memberId..."

        thread {
            try {
                val encodedId = URLEncoder.encode(memberId, "UTF-8")
                val url =
                    "$APPS_SCRIPT_URL?action=attendance&memberId=$encodedId"

                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    val result = response.body?.string() ?: ""

                    runOnUiThread {
                        statusText.text =
                            if (response.isSuccessful &&
                                result.contains("SUCCESS")
                            ) {
                                "ATTENDANCE RECORDED: $memberId"
                            } else {
                                "FAILED: $result"
                            }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text = "ERROR: ${e.message}"
                }
            }
        }
    }
}

