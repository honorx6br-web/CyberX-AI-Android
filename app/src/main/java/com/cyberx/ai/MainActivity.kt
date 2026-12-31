package com.cyberx.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var input: EditText
    private lateinit var send: Button
    private lateinit var collaborate: Button
    private val endpoint = "http://127.0.0.1:11434/api/generate"
    private val model = "qwen2.5:1.5b"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 13, 18)
        window.navigationBarColor = Color.rgb(8, 13, 18)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 22, 18, 16)
            setBackgroundColor(Color.rgb(8, 13, 18))
        }
        val title = TextView(this).apply {
            text = "⚡ CyberX AI"
            textSize = 27f
            setTextColor(Color.rgb(0, 255, 157))
            gravity = Gravity.CENTER_VERTICAL
        }
        val subtitle = TextView(this).apply {
            text = "LOCAL AI • QWEN 2.5 • OLLAMA"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 14)
        }
        output = TextView(this).apply {
            text = "CyberX AI প্রস্তুত। Ollama চালু রেখে প্রশ্ন করুন।"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
            setTextIsSelectable(true)
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(17, 29, 36))
            addView(output)
        }
        input = EditText(this).apply {
            hint = "আপনার প্রশ্ন বা কোড লিখুন..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            minLines = 3
            maxLines = 6
            gravity = Gravity.TOP
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(24, 38, 45))
        }
        send = Button(this).apply { text = "Send" }
        collaborate = Button(this).apply { text = "⚡ Collaborate" }
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(send, LinearLayout.LayoutParams(0, -2, 1f))
            addView(collaborate, LinearLayout.LayoutParams(0, -2, 1f))
        }

        page.addView(title)
        page.addView(subtitle)
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        page.addView(input, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        page.addView(buttons)
        setContentView(page)

        send.setOnClickListener { submit(false) }
        collaborate.setOnClickListener { submit(true) }
    }

    private fun submit(useCollaboration: Boolean) {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) {
            input.error = "প্রশ্ন লিখুন"
            return
        }
        input.setText("")
        output.text = "আপনার প্রশ্ন:\n$prompt\n\nAI উত্তর তৈরি করছে..."
        send.isEnabled = false
        collaborate.isEnabled = false

        thread {
            val result = try {
                if (useCollaboration) {
                    val developer = generate(
                        "You are CyberX Developer. Create a solution for this task. " +
                        "Use Bengali explanations when appropriate.\n\nTask:\n$prompt"
                    )
                    val review = generate(
                        "You are CyberX Security Reviewer. Review this proposed solution for " +
                        "bugs, security risks and missing error handling. Do not claim it was tested.\n\n" +
                        "Task:\n$prompt\n\nDeveloper solution:\n$developer"
                    )
                    "DEVELOPER AI\n\n$developer\n\nSECURITY REVIEWER\n\n$review"
                } else {
                    generate(prompt)
                }
            } catch (e: Exception) {
                "Local AI সংযোগে সমস্যা: ${e.message}\n\nOllama চালু আছে কি না পরীক্ষা করুন।"
            }

            runOnUiThread {
                output.text = result
                send.isEnabled = true
                collaborate.isEnabled = true
            }
        }
    }

    private fun generate(prompt: String): String {
        val payload = JSONObject().apply {
            put("model", model)
            put("prompt", "You are CyberX AI, a defensive cybersecurity and coding assistant. " +
                "Help with ethical, authorized security work and secure programming. " +
                "Answer in Bengali when the user writes Bengali.\n\n$prompt")
            put("stream", false)
            put("options", JSONObject().apply {
                put("temperature", 0.3)
                put("num_ctx", 2048)
                put("num_predict", 900)
            })
        }
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 300000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (connection.responseCode !in 200..299) {
                throw RuntimeException("HTTP ${connection.responseCode}: $body")
            }
            return JSONObject(body).optString("response", "AI কোনো উত্তর দেয়নি।")
        } finally {
            connection.disconnect()
        }
    }
}
