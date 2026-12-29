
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

    // ILAGAY ANG IYONG GOOGLE APPS SCRIPT WEB APP URL
    private val APPS_SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbxiwo7RqTYVOaAbQSQFIZka2cRCnlO-VcorOtL_4wm0QVEvKGnWYFrQLIBtB1j3pYHKwg/exec
    private val client = OkHttpClient()

    // OFFICIAL PLAN B MEMBERS - 23 MEMBERS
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
        "016" to "RONNIE MANSOS",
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

            if (result.contents == null) {
                statusText.text = "SCAN CANCELLED"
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
            text = "23 REGISTERED MEMBERS"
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
            options.setPrompt("SCAN PLAN B MEMBER QR CODE")
            options.setBeepEnabled(true)
            options.setOrientationLocked(true)
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)

            barcodeLauncher.launch(options)
        }
    }

    private fun processQRCode(qrCode: String) {

        val parts = qrCode.trim().split("|")

        if (parts.size != 4 ||
            parts[0].trim() != "PLANB" ||
            parts[1].trim() != "MEMBER"
        ) {
            statusText.text = "INVALID QR CODE"
            return
        }

        val memberId = parts[2].trim()
        val memberName = parts[3].trim()

        val registeredName = members[memberId]

        if (registeredName == null ||
            !registeredName.equals(memberName, ignoreCase = true)
        ) {
            statusText.text = "INVALID MEMBER DETAILS"
            return
        }

        if (APPS_SCRIPT_URL.startsWith("ILAGAY_")) {
            statusText.text = "SET GOOGLE APPS SCRIPT URL"
            return
        }

        statusText.text = "RECORDING: $registeredName"

        thread {
            try {
                val encodedId =
                    URLEncoder.encode(memberId, "UTF-8")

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
                            result.trim() == "SUCCESS"
                        ) {
                            statusText.text =
                                "PRESENT: $registeredName"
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
