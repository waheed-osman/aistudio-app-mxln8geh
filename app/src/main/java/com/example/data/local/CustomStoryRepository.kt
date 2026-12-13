package com.example.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ImportedTextResult(
    val suggestedTitle: String,
    val content: String
)

class CustomStoryRepository(
    private val context: Context,
    private val dao: CustomStoryDao
) {
    val allStories: Flow<List<CustomStoryEntity>> = dao.observeAllStories()

    fun observeStory(storyId: Long): Flow<CustomStoryEntity?> = dao.observeStoryById(storyId)

    suspend fun addStory(
        title: String,
        moralOrAuthor: String,
        content: String,
        pickedImageUri: Uri?
    ): Long = withContext(Dispatchers.IO) {
        val savedCoverPath = pickedImageUri?.let { copyImageToInternalStorage(it) }
        val entity = CustomStoryEntity(
            title = title.trim(),
            moralOrAuthor = moralOrAuthor.trim().ifBlank { "قصة مضافة" },
            content = content.trim(),
            coverImagePath = savedCoverPath
        )
        dao.insertStory(entity)
    }

    suspend fun deleteStory(story: CustomStoryEntity) = withContext(Dispatchers.IO) {
        story.coverImagePath?.let { path ->
            runCatching { File(path).delete() }
        }
        dao.deleteStoryById(story.id)
    }

    suspend fun readTextFileFromUri(uri: Uri): ImportedTextResult = withContext(Dispatchers.IO) {
        val rawName = resolveDisplayName(uri)
        val cleanTitle = rawName
            ?.substringBeforeLast('.')
            ?.replace('_', ' ')
            ?.replace('-', ' ')
            ?.trim()
            .orEmpty()

        val text = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
        }.orEmpty()

        ImportedTextResult(
            suggestedTitle = cleanTitle,
            content = text.trim()
        )
    }

    private fun copyImageToInternalStorage(uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "story_covers").apply { mkdirs() }
            val outFile = File(dir, "cover_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            outFile.absolutePath
        }.getOrNull()
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }
}
