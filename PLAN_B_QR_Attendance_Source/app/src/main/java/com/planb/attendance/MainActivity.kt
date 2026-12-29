
package com.planb.attendance

import android.os.Bundle
import android.widget.Button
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

    // ILAGAY DITO ANG IYONG GOOGLE APPS SCRIPT WEB APP URL
    private val APPS_SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbzHM3Wfk6RXtKofmfcFMBXRH-TeqMIHT80BhOo-h-OnHASmbQVjIO31qNsrT8upjNVHyg/exec"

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
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        scanButton = findViewById(R.id.scanButton)

        statusText.text = "PLAN B Attendance Ready"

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
                        if (response.isSuccessful &&
                            result.contains("SUCCESS")
                        ) {
                            statusText.text =
                                "ATTENDANCE RECORDED: $memberId"
                        } else {
                            statusText.text =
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
