package com.example.test_android.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.test_android.domain.model.Result
import com.example.test_android.domain.usecase.GetNoteByIdUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Worker для показа напоминаний о заметках.
 */
@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_TAG = "note_reminder"
        const val KEY_NOTE_ID = "note_id"
    }

    override suspend fun doWork(): Result {
        val noteId = inputData.getInt(KEY_NOTE_ID, -1)
        if (noteId == -1) return Result.failure()

        return when (val noteResult = getNoteByIdUseCase(noteId)) {
            is com.example.test_android.domain.model.Result.Success -> {
                noteResult.data?.let { note ->
                    notificationHelper.showNoteReminder(note)
                    Result.success()
                } ?: Result.failure()
            }
            else -> Result.failure()
        }
    }
}
