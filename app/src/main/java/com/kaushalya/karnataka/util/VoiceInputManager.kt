package com.kaushalya.karnataka.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class VoiceEvent {
    data object Ready      : VoiceEvent()
    data object Listening  : VoiceEvent()
    data object Processing : VoiceEvent()
    data class  RmsLevel(val rms: Float)   : VoiceEvent()
    data class  Partial(val text: String)  : VoiceEvent()
    data class  Result(val text: String)   : VoiceEvent()
    data class  Error(val message: String) : VoiceEvent()
}

@Singleton
class VoiceInputManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val LANG_KANNADA = "kn-IN"
        const val LANG_ENGLISH = "en-IN"
    }

    fun listen(language: String = LANG_KANNADA): Flow<VoiceEvent> = callbackFlow {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            trySend(VoiceEvent.Error("Speech recognition not available"))
            close(); return@callbackFlow
        }
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(p: Bundle?)  { trySend(VoiceEvent.Ready) }
            override fun onBeginningOfSpeech()          { trySend(VoiceEvent.Listening) }
            override fun onRmsChanged(rms: Float)       { trySend(VoiceEvent.RmsLevel(rms)) }
            override fun onEndOfSpeech()                { trySend(VoiceEvent.Processing) }
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEvent(t: Int, p: Bundle?)    {}
            override fun onError(error: Int) {
                trySend(VoiceEvent.Error(errorMessage(error))); close()
            }
            override fun onResults(results: Bundle?) {
                val best = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                trySend(VoiceEvent.Result(best)); close()
            }
            override fun onPartialResults(partial: Bundle?) {
                val text = partial?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (text.isNotBlank()) trySend(VoiceEvent.Partial(text))
            }
        })
        recognizer.startListening(intent)
        awaitClose { recognizer.stopListening(); recognizer.destroy() }
    }

    private fun errorMessage(error: Int) = when (error) {
        SpeechRecognizer.ERROR_AUDIO               -> "Audio recording error"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission denied"
        SpeechRecognizer.ERROR_NETWORK             -> "Network error"
        SpeechRecognizer.ERROR_NO_MATCH            -> "No speech recognised — try again"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT      -> "No speech detected"
        else                                       -> "Error ($error)"
    }
}
