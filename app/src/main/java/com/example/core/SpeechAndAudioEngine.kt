package com.example.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class KrishnaTtsManager(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _ttsAvailable = MutableStateFlow(true)
    val ttsAvailable: StateFlow<Boolean> = _ttsAvailable.asStateFlow()

    private val _activeUtteranceTag = MutableStateFlow<String?>(null)
    val activeUtteranceTag: StateFlow<String?> = _activeUtteranceTag.asStateFlow()

    private var lastSpokenText: String = ""
    private var lastLanguage: String = "hi"
    private var lastUtteranceTag: String? = null
    private val utteranceTags = mutableMapOf<String, String?>()

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            Log.e("KrishnaTTS", "TTS init failed", e)
            _ttsAvailable.value = false
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                    _activeUtteranceTag.value = utteranceId?.let { utteranceTags[it] }
                }

                override fun onDone(utteranceId: String?) {
                    utteranceId?.let { utteranceTags.remove(it) }
                    _isSpeaking.value = false
                    _activeUtteranceTag.value = null
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    utteranceId?.let { utteranceTags.remove(it) }
                    _isSpeaking.value = false
                    _activeUtteranceTag.value = null
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    utteranceId?.let { utteranceTags.remove(it) }
                    _isSpeaking.value = false
                    _activeUtteranceTag.value = null
                }
            })
        } else {
            _ttsAvailable.value = false
        }
    }

    private fun selectBestLocale(language: String) {
        val engine = tts ?: return
        val candidates = when (language) {
            "en" -> listOf(Locale.US, Locale("en", "IN"))
            "sa" -> listOf(Locale("sa", "IN"), Locale("hi", "IN"), Locale.US)
            else -> listOf(Locale("hi", "IN"), Locale.US)
        }
        for (locale in candidates) {
            val result = engine.setLanguage(locale)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                return
            }
        }
        engine.setLanguage(Locale.US)
    }

    fun speak(text: String, language: String = "hi", utteranceTag: String? = null) {
        val clean = text.replace("*", "").replace("#", "").trim()
        if (clean.isBlank()) return
        lastSpokenText = clean
        lastLanguage = language
        lastUtteranceTag = utteranceTag
        if (_isMuted.value || !isReady || tts == null) return

        selectBestLocale(language)
        tts?.setSpeechRate(if (language == "sa") 0.85f else 0.92f)
        tts?.setPitch(0.96f)
        val utteranceId = "krishna_${System.currentTimeMillis()}"
        utteranceTags[utteranceId] = utteranceTag
        _activeUtteranceTag.value = utteranceTag
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun replay() {
        if (lastSpokenText.isNotBlank()) {
            speak(lastSpokenText, lastLanguage, lastUtteranceTag)
        }
    }

    fun stop() {
        tts?.stop()
        utteranceTags.clear()
        _isSpeaking.value = false
        _activeUtteranceTag.value = null
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        if (next) stop()
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        utteranceTags.clear()
        _isSpeaking.value = false
        _activeUtteranceTag.value = null
    }
}

class KrishnaSpeechRecognizer(context: Context) {
    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    val isAvailable: Boolean = SpeechRecognizer.isRecognitionAvailable(appContext)

    fun startListening(
        language: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isAvailable) {
            onError(
                if (language == "en") "Speech recognition is unavailable on this device. Please use text mode."
                else "इस डिवाइस पर वॉइस रिकग्निशन उपलब्ध नहीं है। कृपया टेक्स्ट मोड का उपयोग करें।"
            )
            return
        }
        stopListening()
        try {
            recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        _isListening.value = false
                    }

                    override fun onError(error: Int) {
                        _isListening.value = false
                        val msg = if (language == "en") {
                            "Could not hear clearly (code $error). Try again or type."
                        } else {
                            "स्पष्ट आवाज़ नहीं मिल सकी (कोड $error)। पुनः बोलें या लिखें।"
                        }
                        onError(msg)
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull().orEmpty().trim()
                        _partialText.value = ""
                        if (spoken.isNotBlank()) onResult(spoken)
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        _partialText.value = matches?.firstOrNull().orEmpty()
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (language == "en") "en-IN" else "hi-IN")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            _isListening.value = false
            onError(e.localizedMessage ?: "Voice capture error")
        }
    }

    fun stopListening() {
        _isListening.value = false
        try {
            recognizer?.stopListening()
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }
}

/**
 * Generates peaceful offline Tanpura / Om harmonic soundscapes using Android AudioTrack.
 */
class DevotionalAudioPlayer {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var playbackJob: Job? = null
    private var audioTrack: AudioTrack? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _activeTrackKey = MutableStateFlow("om_drone")
    val activeTrackKey: StateFlow<String> = _activeTrackKey.asStateFlow()

    fun startTrack(trackKey: String) {
        stop()
        _activeTrackKey.value = trackKey
        _isPlaying.value = true

        val sampleRate = 22050
        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        track.play()

        playbackJob = scope.launch {
            val samples = ShortArray(1024)
            var phase = 0L
            val baseFreq = when (trackKey) {
                "sleep_calm" -> 110.0 // Deep A2 calming drone
                "flute_ambience" -> 146.83 // D3 warm drone
                else -> 136.1 // Classic Om C#3 resonance
            }
            while (isActive && _isPlaying.value) {
                for (i in samples.indices) {
                    val t = (phase + i).toDouble() / sampleRate
                    val envelope = 0.65 + 0.35 * sin(2.0 * PI * 0.12 * t)
                    val fundamental = sin(2.0 * PI * baseFreq * t)
                    val fifth = 0.45 * sin(2.0 * PI * (baseFreq * 1.5) * t)
                    val octave = 0.25 * sin(2.0 * PI * (baseFreq * 2.0) * t)
                    val mixed = (fundamental + fifth + octave) / 1.7 * envelope * 0.22
                    samples[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                }
                phase += samples.size
                try {
                    track.write(samples, 0, samples.size)
                } catch (_: Exception) {
                    break
                }
            }
        }
    }

    fun stop() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
    }
}

object DevotionalNotifier {
    private const val CHANNEL_ID = "krishna_daily_wisdom"

    fun sendReminderNotification(context: Context, title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Krishna Motivation",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(1008, notification)
        } catch (_: SecurityException) {
        }
    }
}
