
package com.planb.attendance

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private val APPS_SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbzHM3Wfk6RXtKofmfcFMBXRH-TeqMIHT80BhOo-h-OnHASmbQVjIO31qNsrT8upjNVHyg/exec"

    private val client = OkHttpClient()

    private lateinit var statusText: TextView
    private lateinit var scanButton: Button

    private val qrLauncher =
        registerForActivityResult(ScanContract()) { result ->

            if (result.contents != null) {
                processQRCode(result.contents)
            } else {
                statusText.text = "Scanning cancelled"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        scanButton = findViewById(R.id.scanButton)

        scanButton.setOnClickListener {
            startQRScanner()
        }
    }

    private fun startQRScanner() {
        val options = ScanOptions()
        options.setPrompt("Scan PLAN B Member QR Code")
        options.setBeepEnabled(true)
        options.setOrientationLocked(false)
        qrLauncher.launch(options)
    }

    private fun processQRCode(qrData: String) {

        val parts = qrData.split("|")

        if (parts.size != 3 ||
            parts[0] != "PLANB" ||
            parts[1] != "MEMBER" ||
            parts[2].isBlank()
        ) {
            statusText.text = "Invalid PLAN B QR Code"
            return
        }

        val memberId = parts[2]

        statusText.text = "Recording attendance..."

        sendAttendance(memberId)
    }

    private fun sendAttendance(memberId: String) {

        val encodedId = URLEncoder.encode(memberId, "UTF-8")

        val url = "$APPS_SCRIPT_URL?action=attendance&memberId=$encodedId"

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    statusText.text = "Failed: ${e.message}"
                }
            }

            override fun onResponse(call: Call, response: Response) {

                val result = response.body?.string().orEmpty()

                runOnUiThread {
                    if (response.isSuccessful &&
                        result.contains("SUCCESS")
                    ) {
                        statusText.text = "Attendance Recorded!"
                        Toast.makeText(
                            this@MainActivity,
                            "PLAN B attendance saved!",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        statusText.text = "Recording failed: $result"
                    }
                }

                response.close()
            }
        })
    }
}

