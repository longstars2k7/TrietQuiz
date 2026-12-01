package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.R

class QuizSoundManager(context: Context) {

    private val appContext: Context = context.applicationContext
    private var soundPool: SoundPool? = null
    private var correctSoundId: Int = 0
    private var wrongSoundId: Int = 0
    private var alertSoundId: Int = 0
    private var celebrationSoundId: Int = 0
    private val loadedIds = HashSet<Int>()

    private var bgmPlayer: MediaPlayer? = null

    init {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()

            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    loadedIds.add(sampleId)
                }
            }

            correctSoundId = pool.load(appContext, R.raw.sfx_correct, 1)
            wrongSoundId = pool.load(appContext, R.raw.sfx_wrong, 1)
            alertSoundId = pool.load(appContext, R.raw.sfx_alert, 1)
            celebrationSoundId = pool.load(appContext, R.raw.sfx_celebration, 1)
            soundPool = pool
        } catch (_: Throwable) {
            soundPool = null
        }
    }

    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        playSound(correctSoundId, volume = 0.92f)
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        playSound(wrongSoundId, volume = 0.90f)
    }

    fun playAlert(enabled: Boolean = true) {
        if (!enabled) return
        playSound(alertSoundId, volume = 1.0f)
    }

    fun playCelebration(enabled: Boolean) {
        if (!enabled) return
        playSound(celebrationSoundId, volume = 0.98f)
    }

    fun startOrResumeBgm() {
        try {
            val existing = bgmPlayer
            if (existing == null) {
                val created = MediaPlayer.create(appContext, R.raw.bgm_quizizz)
                if (created != null) {
                    created.isLooping = true
                    created.setVolume(0.42f, 0.42f)
                    created.start()
                    bgmPlayer = created
                }
            } else if (!existing.isPlaying) {
                existing.isLooping = true
                existing.start()
            }
        } catch (_: Throwable) {
            // Ignore audio playback issues in headless/test environments
        }
    }

    fun pauseBgm() {
        try {
            val player = bgmPlayer ?: return
            if (player.isPlaying) {
                player.pause()
            }
        } catch (_: Throwable) {
            // Safe ignore
        }
    }

    fun stopBgm() {
        val player = bgmPlayer ?: return
        bgmPlayer = null
        try {
            if (player.isPlaying) {
                player.stop()
            }
        } catch (_: Throwable) {
            // Safe ignore
        } finally {
            try {
                player.release()
            } catch (_: Throwable) {
                // Safe ignore
            }
        }
    }

    private fun playSound(soundId: Int, volume: Float) {
        if (soundId == 0 || !loadedIds.contains(soundId)) return
        try {
            soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
        } catch (_: Throwable) {
            // Ignore audio playback errors on devices without audio output
        }
    }

    fun release() {
        stopBgm()
        try {
            soundPool?.release()
        } catch (_: Throwable) {
            // Safe cleanup
        } finally {
            soundPool = null
            loadedIds.clear()
        }
    }
}
