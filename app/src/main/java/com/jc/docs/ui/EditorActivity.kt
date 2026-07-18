package com.jc.docs.ui

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jc.docs.databinding.ActivityEditorBinding
import java.io.File
import java.io.FileOutputStream

class EditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditorBinding
    private var filePath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        filePath = intent.getStringExtra("file_path")
        loadDocument()

        binding.editorTabs.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                binding.panelHome.visibility = if (tab?.position == 0) View.VISIBLE else View.GONE
                binding.panelInsert.visibility = if (tab?.position == 1) View.VISIBLE else View.GONE
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        binding.btnSave.setOnClickListener {
            saveDocument()
        }

        binding.btnBold.setOnClickListener {
            toggleStyle(android.graphics.Typeface.BOLD)
        }

        binding.btnItalic.setOnClickListener {
            toggleStyle(android.graphics.Typeface.ITALIC)
        }
    }

    private fun loadDocument() {
        if (filePath != null) {
            val file = File(filePath!!)
            if (file.exists()) {
                val content = file.readText()
                binding.etDocumentBody.setText(content)
            }
        }
    }

    private fun saveDocument() {
        val content = binding.etDocumentBody.text.toString()
        if (filePath == null) {
            val docsDir = getExternalFilesDir(null)
            val file = File(docsDir, "NewDoc_${System.currentTimeMillis()}.txt")
            filePath = file.absolutePath
        }

        try {
            val file = File(filePath!!)
            FileOutputStream(file).use { out ->
                out.write(content.toByteArray())
            }
            Toast.makeText(this, "Document saved!", Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleStyle(style: Int) {
        val start = binding.etDocumentBody.selectionStart
        val end = binding.etDocumentBody.selectionEnd
        if (start < end) {
            val spannable = SpannableStringBuilder(binding.etDocumentBody.text)
            spannable.setSpan(StyleSpan(style), start, end, SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE)
            binding.etDocumentBody.text = spannable
            binding.etDocumentBody.setSelection(start, end)
        }
    }
}