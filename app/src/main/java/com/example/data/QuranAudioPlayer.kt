package com.example.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AudioPlayerState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val currentSurahNumber: Int? = null,
    val currentSurahName: String = "",
    val currentReciterId: String = "afs",
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val repeatTarget: Int = 1, // 0 = infinite loop
    val currentRepeat: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null
)

class QuranAudioPlayer(private val scope: CoroutineScope) {
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    fun playSurah(
        surahNumber: Int,
        surahName: String,
        reciter: ReciterInfo,
        repeatTarget: Int = _state.value.repeatTarget
    ) {
        val url = reciter.surahAudioUrl(surahNumber)
        releasePlayer()

        _state.update {
            it.copy(
                isLoading = true,
                isPlaying = false,
                currentSurahNumber = surahNumber,
                currentSurahName = surahName,
                currentReciterId = reciter.id,
                positionMs = 0,
                durationMs = 0,
                repeatTarget = repeatTarget,
                currentRepeat = 1,
                errorMessage = null
            )
        }

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    applySpeed(player, _state.value.playbackSpeed)
                    player.start()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = true,
                            durationMs = player.duration.coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    startTicker()
                }
                setOnCompletionListener { player ->
                    val s = _state.value
                    val shouldRepeat = s.repeatTarget == 0 || s.currentRepeat < s.repeatTarget
                    if (shouldRepeat) {
                        _state.update { it.copy(currentRepeat = it.currentRepeat + 1, positionMs = 0) }
                        player.seekTo(0)
                        player.start()
                    } else {
                        _state.update { it.copy(isPlaying = false, positionMs = 0, currentRepeat = 1) }
                        stopTicker()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = false,
                            errorMessage = "تعذّر تشغيل التلاوة حالياً، تأكد من اتصال الإنترنت أو اختر قارئاً آخر."
                        )
                    }
                    stopTicker()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _state.update {
                it.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorMessage = "تعذّر تحميل التلاوة الصوتية."
                )
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
                stopTicker()
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startTicker()
            }
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        runCatching {
            mp.seekTo(positionMs.coerceIn(0, _state.value.durationMs))
            _state.update { it.copy(positionMs = positionMs) }
        }
    }

    fun setRepeatTarget(target: Int) {
        _state.update { it.copy(repeatTarget = target, currentRepeat = 1) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped) }
        mediaPlayer?.let { applySpeed(it, clamped) }
    }

    fun stop() {
        releasePlayer()
        _state.update {
            it.copy(
                isPlaying = false,
                isLoading = false,
                positionMs = 0,
                currentRepeat = 1,
                errorMessage = null
            )
        }
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                player.playbackParams = PlaybackParams().setSpeed(speed)
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch(Dispatchers.Main) {
            while (true) {
                delay(500L)
                val mp = mediaPlayer ?: break
                runCatching {
                    if (mp.isPlaying) {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition,
                                durationMs = mp.duration.coerceAtLeast(it.durationMs)
                            )
                        }
                    }
                }
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    fun releasePlayer() {
        stopTicker()
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
