package com.jc.docs.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.EditText
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jc.docs.databinding.ActivitySpreadsheetBinding
import java.io.File
import java.io.FileOutputStream

class SpreadsheetActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySpreadsheetBinding
    private var filePath: String? = null
    private val matrix = Array(15) { Array(6) { "" } }
    private val cellViews = Array(15) { Array(6) { null as EditText? } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySpreadsheetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        filePath = intent.getStringExtra("file_path")
        setupGrid()
        loadSheet()

        binding.btnSaveSheet.setOnClickListener {
            saveSheet()
        }
    }

    private fun setupGrid() {
        val table = binding.tableLayout

        // Add header row (A, B, C...)
        val headerRow = TableRow(this)
        val cornerHeader = TextView(this).apply {
            text = ""
            setBackgroundColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }
        headerRow.addView(cornerHeader)

        for (col in 0 until 6) {
            val cellHeader = TextView(this).apply {
                text = ('A'.code + col).toChar().toString()
                setBackgroundColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(24, 12, 24, 12)
            }
            headerRow.addView(cellHeader)
        }
        table.addView(headerRow)

        // Add index rows with EditTexts
        for (row in 0 until 15) {
            val tableRow = TableRow(this)

            // Row number
            val indexCell = TextView(this).apply {
                text = (row + 1).toString()
                setBackgroundColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(12, 12, 12, 12)
            }
            tableRow.addView(indexCell)

            for (col in 0 until 6) {
                val inputCell = EditText(this).apply {
                    setText("")
                    setBackgroundResource(android.R.drawable.editbox_background_normal)
                    setPadding(12, 8, 12, 8)
                    width = 200
                }
                cellViews[row][col] = inputCell
                tableRow.addView(inputCell)
            }
            table.addView(tableRow)
        }
    }

    private fun loadSheet() {
        if (filePath != null) {
            val file = File(filePath!!)
            if (file.exists()) {
                val lines = file.readLines()
                for (row in 0 minOf lines.size until 15) {
                    val parts = lines[row].split(",")
                    for (col in 0 minOf parts.size until 6) {
                        matrix[row][col] = parts[col]
                        cellViews[row][col]?.setText(parts[col])
                    }
                }
            }
        }
    }

    private fun saveSheet() {
        if (filePath == null) {
            val docsDir = getExternalFilesDir(null)
            val file = File(docsDir, "NewSheet_${System.currentTimeMillis()}.csv")
            filePath = file.absolutePath
        }

        try {
            val file = File(filePath!!)
            FileOutputStream(file).use { out ->
                for (row in 0 until 15) {
                    val line = (0 until 6).joinToString(",") { col ->
                        cellViews[row][col]?.text?.toString() ?: ""
                    }
                    out.write((line + "\n").toByteArray())
                }
            }
            Toast.makeText(this, "Spreadsheet saved!", Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}