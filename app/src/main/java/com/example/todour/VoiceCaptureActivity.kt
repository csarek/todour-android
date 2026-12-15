package com.example.todour

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VoiceCaptureActivity : ComponentActivity() {

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val target = intent.getStringExtra(EXTRA_TARGET) ?: TARGET_INBOX
        if (result.resultCode == Activity.RESULT_OK) {
            val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = results?.firstOrNull()?.trim()
            if (!text.isNullOrBlank()) {
                if (target == TARGET_INBOX) saveToInbox(text) else saveToJournal(text)
                Toast.makeText(this, "Elmentve", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Mondd a jegyzetet...")
        }

        try {
            speechLauncher.launch(recognizerIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "Nincs elérhető hangfelismerő az eszközön.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun readContent(uri: Uri): String = try {
        contentResolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input)).readText()
        } ?: ""
    } catch (e: Exception) { "" }

    private fun writeContent(uri: Uri, content: String) {
        try {
            contentResolver.openOutputStream(uri, "wt")?.use { output ->
                OutputStreamWriter(output).use { it.write(content) }
            }
        } catch (e: Exception) { }
    }

    private fun saveToInbox(text: String) {
        val prefs = getSharedPreferences("todour_prefs", MODE_PRIVATE)
        val vaultUriString = prefs.getString("vault_uri", null) ?: return
        val root = DocumentFile.fromTreeUri(this, Uri.parse(vaultUriString)) ?: return
        val inboxFile = root.listFiles().find { it.name?.equals("inbox.md", ignoreCase = true) == true }
            ?: root.createFile("text/markdown", "inbox.md") ?: return
        val previous = readContent(inboxFile.uri)
        val newContent = if (previous.isBlank()) "- $text" else "$previous\n- $text"
        writeContent(inboxFile.uri, newContent)
    }

    private fun saveToJournal(text: String) {
        val prefs = getSharedPreferences("todour_prefs", MODE_PRIVATE)
        val vaultUriString = prefs.getString("vault_uri", null) ?: return
        val pattern = prefs.getString("journal_date_format", "yyyy_MM_dd") ?: "yyyy_MM_dd"
        val root = DocumentFile.fromTreeUri(this, Uri.parse(vaultUriString)) ?: return
        val journalsFolder = root.findFile("journals")?.takeIf { it.isDirectory }
            ?: root.createDirectory("journals") ?: return
        val fileName = SimpleDateFormat(pattern, Locale.getDefault()).format(Date()) + ".md"
        val existing = journalsFolder.findFile(fileName)
        val previous = existing?.let { readContent(it.uri) } ?: ""
        val newContent = if (previous.isBlank()) text else "$previous\n\n$text"
        val targetFile = existing ?: journalsFolder.createFile("text/markdown", fileName)
        val targetUri = targetFile?.uri ?: return
        writeContent(targetUri, newContent)
    }

    companion object {
        const val EXTRA_TARGET = "voice_target"
        const val TARGET_INBOX = "inbox"
        const val TARGET_JOURNAL = "journal"
    }
}
