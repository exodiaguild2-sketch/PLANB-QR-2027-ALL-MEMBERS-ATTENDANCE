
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

    // GOOGLE APPS SCRIPT WEB APP URL
    private val APPS_SCRIPT_URL: String =
        "https://script.google.com/macros/s/AKfycbzR-2Kk3p05l3AKWU9ixPDKNFtTUdA_0h977aHsmDUiFbLGJEq7RWbXddvTObGJyOLfXA/exec"

    private val client = OkHttpClient()

    // OFFICIAL PLAN B MEMBERS - 24 MEMBERS
    private val members = mapOf(
        "001" to "ELGIE LLAGUNO",
        "002" to "ELIZA MYCHELLE MONTOYO",
        "003" to "JACELLA ZYRIE LOPERA",
        "004" to "JAY MALLETE",
        "005" to "JIERSON LORENA",
        "006" to "JIMBOY ALCANTARA",
        "007" to "JOHN MARCELLANA",
        "008" to "JYSTER NUYDA",
        "009" to "KENNETH LEQUIGAN",
        "010" to "KYLA JOY BAROLA",
        "011" to "MARK DENIEL",
        "012" to "JOHN REY MAROLLANO",
        "013" to "MJ BAGASALA",
        "014" to "ROCEL PONTUYA",
        "015" to "PRECIOUS PAULINE PONTUYA",
        "016" to "RONNIA MANSOS",
        "017" to "SAMANTHA ANTIQUERA",
        "018" to "MARK ACEL LLAGUNO",
        "019" to "MARCO AURELLANO",
        "020" to "GRAY ANONUEVO",
        "021" to "LAWRENZ ESPERANZA",
        "022" to "JANE MARLYN",
        "023" to "LEIANN BELLEZA",
        "024" to "JOSHUA MARCELLANA"
    )

    private val barcodeLauncher =
        registerForActivityResult(ScanContract()) { result ->
            if (result.contents != null) {
                processQRCode(result.contents)
            } else {
                statusText.text = "SCAN CANCELLED"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "PLAN B"
            textSize = 32f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "QR ATTENDANCE SYSTEM"
            textSize = 18f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }

        scanButton = Button(this).apply {
            text = "SCAN MEMBER QR"
            textSize = 18f
            setOnClickListener {
                startScanner()
            }
        }

        statusText = TextView(this).apply {
            text = "READY TO SCAN"
            textSize = 18f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 0)
        }

        mainLayout.addView(title)
        mainLayout.addView(subtitle)
        mainLayout.addView(scanButton)
        mainLayout.addView(statusText)

        setContentView(mainLayout)
    }

    private fun startScanner() {
        val options = ScanOptions().apply {
            setPrompt("I-scan ang PLAN B member QR code")
            setBeepEnabled(true)
            setOrientationLocked(false)
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        }

        barcodeLauncher.launch(options)
    }

    private fun processQRCode(qrCode: String) {

        val parts = qrCode.trim().split("|")

        if (parts.size != 4 ||
            parts[0] != "PLANB" ||
            parts[1] != "MEMBER"
        ) {
            statusText.text = "INVALID QR CODE"
            return
        }

        val memberId = parts[2].trim()
        val scannedName = parts[3].trim()

        val registeredName = members[memberId]

        if (registeredName == null ||
            !registeredName.equals(scannedName, ignoreCase = true)
        ) {
            statusText.text = "UNKNOWN MEMBER"
            return
        }

        statusText.text = "SENDING ATTENDANCE..."
        scanButton.isEnabled = false

        thread {
            try {
                val encodedId = URLEncoder.encode(memberId, "UTF-8")

                val request = Request.Builder()
                    .url("$APPS_SCRIPT_URL?action=attendance&memberId=$encodedId")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->

                    val body = response.body?.string()?.trim()

                    runOnUiThread {
                        scanButton.isEnabled = true

                        if (response.isSuccessful && body == "SUCCESS") {
                            statusText.text =
                                "ATTENDANCE SUCCESS!\nPRESENT: $registeredName"
                        } else {
                            statusText.text =
                                "ATTENDANCE FAILED:\n${body ?: "NO RESPONSE"}"
                        }
                    }
                }

            } catch (e: Exception) {

                runOnUiThread {
                    scanButton.isEnabled = true
                    statusText.text =
                        "CONNECTION ERROR:\n${e.message}"
                }
            }
        }
    }
}
