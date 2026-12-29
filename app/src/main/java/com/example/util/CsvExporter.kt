package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.HostelMealSummary
import com.example.data.model.StudentSelectionRow
import java.io.IOException

object CsvExporter {

    fun buildStudentReportCsv(
        date: String,
        scopeTitle: String,
        rows: List<StudentSelectionRow>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Report,Hostel Food Management - ${escapeCsv(scopeTitle)}")
        sb.appendLine("Date,${escapeCsv(date)}")
        sb.appendLine()
        sb.appendLine("Student Name,Email,Roll Number,Hostel,Status,Breakfast,Lunch,Evening Snacks,Dinner,Last Updated")
        rows.forEach { row ->
            val updatedText = row.updatedAt?.let { DateTimeUtils.formatTimestamp(it) } ?: "Not Submitted"
            sb.appendLine(
                listOf(
                    row.name,
                    row.email,
                    row.rollNumber,
                    row.hostelName,
                    if (row.hasSubmitted) "Submitted" else "Not Submitted",
                    row.breakfast.label,
                    row.lunch.label,
                    row.snacks.label,
                    row.dinner.label,
                    updatedText
                ).joinToString(",") { escapeCsv(it) }
            )
        }
        return sb.toString()
    }

    fun buildSummaryReportCsv(
        date: String,
        summaries: List<HostelMealSummary>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Report,Hostel Food Management - College-Wide Summary")
        sb.appendLine("Date,${escapeCsv(date)}")
        sb.appendLine()
        sb.appendLine("Hostel,Code,Total Students,Not Submitted,Breakfast EAT,Breakfast SKIP,Lunch EAT,Lunch SKIP,Snacks EAT,Snacks SKIP,Dinner EAT,Dinner SKIP")
        summaries.forEach { s ->
            val b = s.breakdown
            sb.appendLine(
                listOf(
                    s.hostelName,
                    s.hostelCode,
                    b.totalStudents.toString(),
                    b.notSubmittedCount.toString(),
                    b.breakfast.eat.toString(),
                    b.breakfast.skip.toString(),
                    b.lunch.eat.toString(),
                    b.lunch.skip.toString(),
                    b.snacks.eat.toString(),
                    b.snacks.skip.toString(),
                    b.dinner.eat.toString(),
                    b.dinner.skip.toString()
                ).joinToString(",") { escapeCsv(it) }
            )
        }
        return sb.toString()
    }

    fun writeCsvToUri(context: Context, uri: Uri, content: String): Result<Unit> {
        return try {
            val stream = context.contentResolver.openOutputStream(uri)
                ?: return Result.failure(IOException("Unable to open destination file"))
            stream.use { out ->
                // Add UTF-8 BOM for reliable Excel compatibility
                out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                out.write(content.toByteArray(Charsets.UTF_8))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareCsvText(context: Context, title: String, content: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    }

    /**
     * Escapes CSV fields and guards against spreadsheet formula injection.
     */
    private fun escapeCsv(raw: String): String {
        val sanitized = if (raw.isNotEmpty() && (raw[0] == '=' || raw[0] == '+' || raw[0] == '-' || raw[0] == '@')) {
            "'$raw"
        } else {
            raw
        }
        val escaped = sanitized.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
