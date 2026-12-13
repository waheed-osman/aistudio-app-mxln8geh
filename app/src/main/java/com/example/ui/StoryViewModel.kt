package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.StorySpeaker
import com.example.audio.TtsPlaybackState
import com.example.data.QuizQuestion
import com.example.data.ReadingPreferencesRepository
import com.example.data.ReadingProgressState
import com.example.data.StoryChapter
import com.example.data.StoryCharacter
import com.example.data.StoryRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CustomStoryEntity
import com.example.data.local.CustomStoryRepository
import com.example.data.local.ImportedTextResult
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StoryUiState(
    val chapters: List<StoryChapter> = StoryRepository.chapters,
    val characters: List<StoryCharacter> = StoryRepository.characters,
    val quizQuestions: List<QuizQuestion> = StoryRepository.quizQuestions,
    val progress: ReadingProgressState = ReadingProgressState(),
    val ttsState: TtsPlaybackState = TtsPlaybackState(),
    val customStories: List<CustomStoryEntity> = emptyList()
)

class StoryViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = ReadingPreferencesRepository(application)
    private val customStoryRepository = CustomStoryRepository(
        context = application,
        dao = AppDatabase.getInstance(application).customStoryDao()
    )
    private val speaker = StorySpeaker(application)

    val uiState: StateFlow<StoryUiState> = combine(
        preferencesRepository.progressFlow,
        speaker.state,
        customStoryRepository.allStories
    ) { progress, ttsState, customStories ->
        StoryUiState(
            progress = progress,
            ttsState = ttsState,
            customStories = customStories
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StoryUiState()
    )

    fun openChapter(chapterId: Int) {
        speaker.stop()
        viewModelScope.launch {
            preferencesRepository.setLastReadChapter(chapterId)
        }
    }

    fun markChapterCompleted(chapterId: Int) {
        viewModelScope.launch {
            preferencesRepository.markChapterCompleted(chapterId)
        }
    }

    fun markInteractionCompleted(chapterId: Int) {
        viewModelScope.launch {
            preferencesRepository.markInteractionCompleted(chapterId)
        }
    }

    fun toggleNightMode() {
        val next = !uiState.value.progress.isNightMode
        viewModelScope.launch {
            preferencesRepository.setNightMode(next)
        }
    }

    fun increaseFontSize() {
        val next = (uiState.value.progress.fontScaleLevel + 1).coerceAtMost(2)
        viewModelScope.launch {
            preferencesRepository.setFontScaleLevel(next)
        }
    }

    fun decreaseFontSize() {
        val next = (uiState.value.progress.fontScaleLevel - 1).coerceAtLeast(0)
        viewModelScope.launch {
            preferencesRepository.setFontScaleLevel(next)
        }
    }

    fun speakChapter(chapter: StoryChapter, startIndex: Int = 0) {
        val segments = chapter.segments.map { it.speechText }
        speaker.speakSegments(segments, startIndex)
    }

    fun speakParagraphs(paragraphs: List<String>, startIndex: Int = 0) {
        speaker.speakSegments(paragraphs, startIndex)
    }

    fun speakQuote(text: String) {
        speaker.speakSingle(text)
    }

    fun stopSpeaking() {
        speaker.stop()
    }

    fun toggleSpeechSpeed() {
        speaker.toggleSpeed()
    }

    fun saveQuizScore(score: Int) {
        viewModelScope.launch {
            preferencesRepository.updateQuizBestScore(score)
        }
    }

    fun resetAllProgress() {
        speaker.stop()
        viewModelScope.launch {
            preferencesRepository.resetProgress()
        }
    }

    suspend fun importTextFile(uri: Uri): ImportedTextResult =
        customStoryRepository.readTextFileFromUri(uri)

    fun addCustomStory(
        title: String,
        moralOrAuthor: String,
        content: String,
        coverImageUri: Uri?,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val newId = customStoryRepository.addStory(
                title = title,
                moralOrAuthor = moralOrAuthor,
                content = content,
                pickedImageUri = coverImageUri
            )
            onSaved(newId)
        }
    }

    fun deleteCustomStory(story: CustomStoryEntity, onDeleted: () -> Unit = {}) {
        speaker.stop()
        viewModelScope.launch {
            customStoryRepository.deleteStory(story)
            onDeleted()
        }
    }

    override fun onCleared() {
        super.onCleared()
        speaker.release()
    }
}
