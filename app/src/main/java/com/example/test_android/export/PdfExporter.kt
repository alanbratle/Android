package com.example.test_android.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.test_android.R
import com.example.test_android.domain.model.Note
import com.example.test_android.util.DateUtils
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Экспорт заметок в PDF-файл.
 */
@Singleton
class PdfExporter @Inject constructor(
    private val context: Context
) {

    companion object {
        private const val PAGE_WIDTH = 595  // A4 в точках (72 dpi)
        private const val PAGE_HEIGHT = 842
        private const val MARGIN = 50
        private const val TITLE_SIZE = 18f
        private const val BODY_SIZE = 12f
        private const val META_SIZE = 10f
        private const val LINE_HEIGHT = 16f
    }

    fun exportSingleNote(note: Note): Result<String> {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            drawNotePage(canvas, note)

            pdfDocument.finishPage(page)

            val fileName = "Заметка_${note.title.replace(Regex("[^\w\s-]"), "_")}_${System.currentTimeMillis()}.pdf"
            val uri = savePdf(pdfDocument, fileName)
            pdfDocument.close()

            Result.success(uri.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportAllNotes(notes: List<Note>): Result<String> {
        return try {
            val pdfDocument = PdfDocument()
            var pageNumber = 1

            notes.forEach { note ->
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                val page = pdfDocument.startPage(pageInfo)
                drawNotePage(page.canvas, note)
                pdfDocument.finishPage(page)
                pageNumber++
            }

            val fileName = "Заметки_${notes.size}_шт_${System.currentTimeMillis()}.pdf"
            val uri = savePdf(pdfDocument, fileName)
            pdfDocument.close()

            Result.success(uri.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawNotePage(canvas: Canvas, note: Note) {
        val titlePaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = TITLE_SIZE
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = BODY_SIZE
        }
        val metaPaint = Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = META_SIZE
        }
        val linePaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 1f
        }

        var y = MARGIN + TITLE_SIZE

        // Заголовок
        canvas.drawText(note.title, MARGIN.toFloat(), y, titlePaint)
        y += LINE_HEIGHT * 2

        // Линия-разделитель
        canvas.drawLine(MARGIN.toFloat(), y - 10, (PAGE_WIDTH - MARGIN).toFloat(), y - 10, linePaint)

        // Метаданные
        val metaText = "Категория: ${getCategoryName(note.category)} | Приоритет: ${getPriorityName(note.priority)} | ${DateUtils.formatFull(note.updatedAt)}"
        canvas.drawText(metaText, MARGIN.toFloat(), y, metaPaint)
        y += LINE_HEIGHT * 2

        // Содержание (с переносом строк)
        val words = note.content.split(" ")
        var line = ""
        words.forEach { word ->
            val testLine = if (line.isEmpty()) word else "$line $word"
            val width = bodyPaint.measureText(testLine)
            if (width > PAGE_WIDTH - MARGIN * 2) {
                canvas.drawText(line, MARGIN.toFloat(), y, bodyPaint)
                y += LINE_HEIGHT
                line = word
                if (y > PAGE_HEIGHT - MARGIN) return // Не выходим за пределы страницы
            } else {
                line = testLine
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, MARGIN.toFloat(), y, bodyPaint)
        }

        // Нижний колонтитул
        val footerPaint = Paint().apply {
            color = android.graphics.Color.LTGRAY
            textSize = 8f
        }
        canvas.drawText(
            "Создано в приложении Мои Заметки",
            MARGIN.toFloat(),
            (PAGE_HEIGHT - 20).toFloat(),
            footerPaint
        )
    }

    private fun savePdf(pdfDocument: PdfDocument, fileName: String): Uri {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ — MediaStore
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/Мои Заметки")
            }
            val uri = context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                contentValues
            )!!
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            uri
        } else {
            // Android 9 и ниже — прямое сохранение
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Мои Заметки")
            dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
    }

    fun sharePdf(uri: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, Uri.parse(uri))
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.export_pdf))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, context.getString(R.string.share))
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun getCategoryName(category: com.example.test_android.domain.model.NoteCategory): String {
        return when (category) {
            com.example.test_android.domain.model.NoteCategory.GENERAL -> "Общее"
            com.example.test_android.domain.model.NoteCategory.WORK -> "Работа"
            com.example.test_android.domain.model.NoteCategory.PERSONAL -> "Личное"
            com.example.test_android.domain.model.NoteCategory.IDEAS -> "Идеи"
            com.example.test_android.domain.model.NoteCategory.SHOPPING -> "Покупки"
        }
    }

    private fun getPriorityName(priority: com.example.test_android.domain.model.NotePriority): String {
        return when (priority) {
            com.example.test_android.domain.model.NotePriority.LOW -> "Низкий"
            com.example.test_android.domain.model.NotePriority.NORMAL -> "Обычный"
            com.example.test_android.domain.model.NotePriority.HIGH -> "Высокий"
            com.example.test_android.domain.model.NotePriority.URGENT -> "Срочный"
        }
    }
}
