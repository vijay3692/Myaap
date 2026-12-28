package com.vijay.assistant

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var output: TextView
    private lateinit var taskInput: EditText
    private lateinit var tts: TextToSpeech
    private val screenCaptureRequest = 701
    private val voiceRequest = 702

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            setBackgroundColor(0xFF101820.toInt())
        }
        fun label(text: String, size: Float = 16f) = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(0xFFF4F7FA.toInt())
            setPadding(0, 10, 0, 10)
        }
        fun button(text: String, action: () -> Unit) = Button(this).apply {
            this.text = text
            setOnClickListener { action() }
        }

        root.addView(label("VIJAY AI", 28f))
        root.addView(label("Clickworker Task Assistant • Android prototype"))
        root.addView(label("Task instructions paste karein:"))
        taskInput = EditText(this).apply {
            hint = "Yahan task ka text paste karein"
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFFB0BEC5.toInt())
            setBackgroundColor(0xFF263746.toInt())
            minLines = 3
            gravity = Gravity.TOP
        }
        root.addView(taskInput, LinearLayout.LayoutParams(-1, -2))
        root.addView(button("🎙 Voice se task boliye") { startVoiceInput() })
        root.addView(button("📷 Screen ka screenshot read karein") { startScreenCaptureConsent() })
        root.addView(button("🧠 Task ko analyse karein") { analyseTask() })
        root.addView(button("🔊 Answer sunayein") {
            if (::tts.isInitialized) tts.speak(output.text.toString(), TextToSpeech.QUEUE_FLUSH, null, "vijay_answer")
        })
        root.addView(label("AI analysis / guidance:", 18f))
        output = label("Ready. Task paste karein ya voice/screenshot se text laayein.")
        root.addView(ScrollView(this).apply { addView(output) },
            LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(label("Note: This prototype does not click Submit or bypass platform checks. Review answers yourself and follow the task's AI-use rules."))
        setContentView(root)
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Task instructions boliye")
        }
        try { startActivityForResult(intent, voiceRequest) }
        catch (_: Exception) { toast("Voice recognition available nahi hai.") }
    }

    private fun startScreenCaptureConsent() {
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(manager.createScreenCaptureIntent(), screenCaptureRequest)
        toast("Android screen-sharing permission maangega. Sirf apni marzi se allow karein.")
    }

    @Deprecated("Legacy activity result for compact prototype")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == voiceRequest && resultCode == Activity.RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            taskInput.setText(spoken)
        } else if (requestCode == screenCaptureRequest && resultCode == Activity.RESULT_OK) {
            output.text = "Screen-capture permission granted for this session. Live capture/OCR service is not included in this starter build yet. You can use Android screenshot + paste task text for now."
        } else if (requestCode == screenCaptureRequest) {
            toast("Screen capture cancel hua.")
        }
    }

    private fun analyseTask() {
        val task = taskInput.text.toString().trim()
        if (task.isEmpty()) {
            output.text = "Pehle task instructions paste karein ya voice se boliye."
            return
        }
        val lower = task.lowercase(Locale.ROOT)
        val category = when {
            listOf("survey", "opinion", "how often", "your experience").any { it in lower } -> "Survey / personal response"
            listOf("image", "picture", "photo", "select the object").any { it in lower } -> "Image classification"
            listOf("search result", "website", "relevance", "query").any { it in lower } -> "Search / relevance evaluation"
            listOf("translate", "translation", "translate the following").any { it in lower } -> "Translation"
            listOf("write", "describe", "summarize", "summary").any { it in lower } -> "Writing / summarization"
            listOf("address", "extract", "enter the data", "data entry").any { it in lower } -> "Data extraction / entry"
            else -> "General task"
        }
        output.text = """
Task category: $category

Instructions received:
$task

Suggested next steps:
1. Identify every instruction and required output format.
2. Check whether the task permits AI assistance. If not, complete it independently.
3. Do not guess personal opinions, unknown facts, or image details.
4. Prepare an answer and verify it against the task requirements.
5. You must review and submit the final response yourself where required.

Prototype status: Local task classification only. For full AI-generated answers, connect an approved AI API in a secure backend; do not put a private API key inside a public APK.
        """.trimIndent()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts.language = Locale("hi", "IN")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}
