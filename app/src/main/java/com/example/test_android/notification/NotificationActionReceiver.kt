package com.example.test_android.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.test_android.domain.model.Note
import com.example.test_android.domain.usecase.DeleteNoteUseCase
import com.example.test_android.domain.usecase.GetNoteByIdUseCase
import com.example.test_android.domain.usecase.SaveNoteUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * BroadcastReceiver для обработки действий в уведомлениях.
 */
@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var getNoteByIdUseCase: GetNoteByIdUseCase

    @Inject
    lateinit var saveNoteUseCase: SaveNoteUseCase

    @Inject
    lateinit var deleteNoteUseCase: DeleteNoteUseCase

    @Inject
    lateinit var notificationHelper: NotificationHelper

    companion object {
        const val ACTION_PIN = "com.example.test_android.action.PIN_NOTE"
        const val ACTION_DELETE = "com.example.test_android.action.DELETE_NOTE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val noteId = intent.getIntExtra("note_id", -1)
        if (noteId == -1) return

        CoroutineScope(Dispatchers.IO).launch {
            when (intent.action) {
                ACTION_PIN -> pinNote(noteId)
                ACTION_DELETE -> deleteNote(noteId)
            }
        }
    }

    private suspend fun pinNote(noteId: Int) {
        val result = getNoteByIdUseCase(noteId)
        if (result is com.example.test_android.domain.model.Result.Success) {
            result.data?.let { note ->
                saveNoteUseCase(note.copy(isPinned = !note.isPinned))
                notificationHelper.cancelNotification(noteId)
            }
        }
    }

    private suspend fun deleteNote(noteId: Int) {
        val result = getNoteByIdUseCase(noteId)
        if (result is com.example.test_android.domain.model.Result.Success) {
            result.data?.let { note ->
                deleteNoteUseCase(note)
                notificationHelper.cancelNotification(noteId)
            }
        }
    }
}
