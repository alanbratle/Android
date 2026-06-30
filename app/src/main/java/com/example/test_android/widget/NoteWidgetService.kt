package com.example.test_android.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.test_android.R
import com.example.test_android.data.local.AppDatabase
import com.example.test_android.data.mapper.NoteMapper
import com.example.test_android.util.DateUtils
import kotlinx.coroutines.runBlocking

/**
 * RemoteViewsService для отображения списка заметок в виджете.
 */
class NoteWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return NoteWidgetFactory(applicationContext, intent)
    }
}

class NoteWidgetFactory(
    private val context: Context,
    private val intent: Intent
) : RemoteViewsService.RemoteViewsFactory {

    private var notes = listOf<com.example.test_android.domain.model.Note>()
    private val appWidgetId = intent.getIntExtra(
        AppWidgetManager.EXTRA_APPWIDGET_ID,
        AppWidgetManager.INVALID_APPWIDGET_ID
    )

    override fun onCreate() {}

    override fun onDataSetChanged() {
        runBlocking {
            val database = AppDatabase.getDatabase(context)
            val entities = database.noteDao().getPinnedNotes()
            // Собираем первое значение из Flow
            entities.collect { list ->
                notes = NoteMapper.toDomainList(list)
            }
        }
    }

    override fun onDestroy() {}

    override fun getCount(): Int = notes.size

    override fun getViewAt(position: Int): RemoteViews {
        val note = notes[position]
        val views = RemoteViews(context.packageName, R.layout.widget_note_item)

        views.setTextViewText(R.id.tvWidgetNoteTitle, note.title)
        views.setTextViewText(R.id.tvWidgetNoteDate, DateUtils.getRelativeTime(note.updatedAt))

        // Цветовая индикация приоритета
        val priorityColor = when (note.priority) {
            com.example.test_android.domain.model.NotePriority.LOW ->
                context.getColor(R.color.priority_low)
            com.example.test_android.domain.model.NotePriority.NORMAL ->
                context.getColor(R.color.priority_normal)
            com.example.test_android.domain.model.NotePriority.HIGH ->
                context.getColor(R.color.priority_high)
            com.example.test_android.domain.model.NotePriority.URGENT ->
                context.getColor(R.color.priority_urgent)
        }
        views.setInt(R.id.vWidgetPriority, "setBackgroundColor", priorityColor)

        // Intent для открытия заметки
        val fillInIntent = Intent().apply {
            putExtra(NoteWidgetProvider.EXTRA_NOTE_ID, note.id)
        }
        views.setOnClickFillInIntent(R.id.llWidgetItem, fillInIntent)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = notes[position].id.toLong()

    override fun hasStableIds(): Boolean = true
}
