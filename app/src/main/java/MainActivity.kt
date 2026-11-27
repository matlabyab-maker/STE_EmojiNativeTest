package com.ste.emojicompare

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var sampleView: TextView
    private lateinit var sampleEditor: EditText
    private lateinit var status: TextView
    private var loadedText: String = sampleText()
    private var showingEditor = false

    companion object {
        private const val REQUEST_OPEN = 3001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        setTestText(loadedText, "Built-in test sample")
        showTextView()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setBackgroundColor(Color.rgb(32, 33, 36))
        }

        val title = TextView(this).apply {
            text = "STE Emoji Compare Test"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(10))
        }
        root.addView(title)

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(actionButton("Open TXT") { openTextFile() }, weightParams())
        actions.addView(actionButton("Sample") {
            setTestText(sampleText(), "Built-in test sample")
            if (showingEditor) showEditText() else showTextView()
        }, weightParams())
        root.addView(actions)

        val modes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(5), 0, dp(5))
        }
        modes.addView(actionButton("TextView") { showTextView() }, weightParams())
        modes.addView(actionButton("EditText") { showEditText() }, weightParams())
        root.addView(modes)

        val note = TextView(this).apply {
            text = "Same text • system default font • no EmojiCompat • no syntax spans"
            textSize = 11f
            setTextColor(0xFFCCCCCC.toInt())
            setPadding(dp(4), dp(3), dp(4), dp(7))
        }
        root.addView(note)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        status = TextView(this).apply {
            textSize = 11f
            setTextColor(0xFFDDDDDD.toInt())
            setPadding(dp(4), dp(7), dp(4), dp(3))
        }
        root.addView(status)
        setContentView(root)
    }

    private fun showTextView() {
        showingEditor = false
        content.removeAllViews()
        val scroll = ScrollView(this)
        sampleView = TextView(this).apply {
            text = loadedText
            textSize = 18f
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.WHITE)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            gravity = Gravity.TOP or Gravity.START
            textDirection = View.TEXT_DIRECTION_FIRST_STRONG
            setTextIsSelectable(true)
            typeface = android.graphics.Typeface.DEFAULT
        }
        scroll.addView(sampleView, ScrollView.LayoutParams(-1, -2))
        content.addView(scroll, LinearLayout.LayoutParams(-1, -1))
        updateStatus("Showing TextView")
    }

    private fun showEditText() {
        showingEditor = true
        content.removeAllViews()
        val scroll = ScrollView(this)
        sampleEditor = EditText(this).apply {
            setText(loadedText)
            textSize = 18f
            setTextColor(Color.BLACK)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.WHITE)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            gravity = Gravity.TOP or Gravity.START
            textDirection = View.TEXT_DIRECTION_FIRST_STRONG
            isSingleLine = false
            setHorizontallyScrolling(false)
            typeface = android.graphics.Typeface.DEFAULT
        }
        scroll.addView(sampleEditor, ScrollView.LayoutParams(-1, -2))
        content.addView(scroll, LinearLayout.LayoutParams(-1, -1))
        updateStatus("Showing EditText (editable)")
    }

    private fun setTestText(value: String, label: String) {
        loadedText = value
        if (::sampleView.isInitialized) sampleView.text = value
        if (::sampleEditor.isInitialized) sampleEditor.setText(value)
        updateStatus("$label • ${value.length} UTF-16 units • ${value.codePointCount(0, value.length)} code points")
    }

    private fun openTextFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/plain", "application/octet-stream"))
        }
        startActivityForResult(intent, REQUEST_OPEN)
    }

    @Deprecated("Deprecated by platform API; retained for minSdk 23 compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_OPEN || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            val text = contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)).readText()
            } ?: error("Unable to read selected file")
            setTestText(text, "Loaded ${uri.lastPathSegment ?: "TXT file"}")
            if (showingEditor) showEditText() else showTextView()
        } catch (e: Exception) {
            Toast.makeText(this, "Open failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 12f
        setOnClickListener { action() }
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, dp(44), 1f).apply {
        marginEnd = dp(3)
    }

    private fun updateStatus(message: String) {
        if (::status.isInitialized) status.text = message
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun sampleText(): String = """
TextMaster — Unicode / Emoji comparison test

Supplemental emoji:
😀 😃 😄 😁 😆 😅 😂 🙂 🙃 😉 😊 😍 🥰 🤩 🥳
👨 👩 🧑 👦 👧 👶 👨‍👩‍👧‍👦 👩‍❤️‍💋‍👨
👨‍⚕️ 👩‍🚀 👨‍🚒 🧑‍🎓 🧑‍💻 🧑‍🔬
🏳️‍🌈 🏴‍☠️ ❤️ ❤️‍🔥 ❤️‍🩹

Flags:
🇮🇷 🇺🇸 🇬🇧 🇯🇵 🇹🇼 🇺🇳

Skin tones:
👍 👍🏻 👍🏼 👍🏽 👍🏾 👍🏿
👋🏻 👋🏽 👋🏿

Mixed text:
فارسی + English + emoji: سلام دنیا! Hello world! 👋🏽 💻 🚀

Sequences:
👨‍👩‍👧‍👦  🧑‍🤝‍🧑  🏃‍♀️  🏳️‍🌈  🇮🇷

End of test.
""".trimIndent()
}
