package com.example.util

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

object SpookyAudioEngine {

    private const val TAG = "SpookyAudioEngine"
    private var audioTrack: AudioTrack? = null
    private var isPlaying = false
    private var playbackJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    /**
     * Synthesizes eerie ambient background drone music.
     * Combines ultra-low sub harmonics (55Hz/56.5Hz) with a slow sinusoidal phase low-frequency 
     * oscillator (LFO) to perfectly simulate breathing wind and supernatural haunting vibrations.
     */
    @Suppress("DEPRECATION")
    fun startSpookyAmbientMusic() {
        if (isPlaying) return
        isPlaying = true

        playbackJob = scope.launch {
            val sampleRate = 22050
            val minSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            
            val bufferSize = if (minSize > 0) minSize else 4096
            
            val track = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    AudioTrack.Builder()
                        .setAudioAttributes(
                            android.media.AudioAttributes.Builder()
                                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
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
                } else {
                    AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferSize,
                        AudioTrack.MODE_STREAM
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to instantiate AudioTrack for spooky music", e)
                isPlaying = false
                return@launch
            }
            
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                Log.e(TAG, "AudioTrack not initialized for ambient music")
                track.release()
                isPlaying = false
                return@launch
            }

            audioTrack = track
            
            try {
                track.play()
            } catch (e: Exception) {
                Log.e(TAG, "Failed play track on ambient sound", e)
                try { track.release() } catch (ex: Exception) {}
                isPlaying = false
                return@launch
            }

            val buffer = ShortArray(bufferSize)
            var phase = 0.0
            var phaseMod = 0.0

            while (isActive && isPlaying) {
                for (i in buffer.indices) {
                    // Spooky wind drone formulas (Low frequency binaural beating + LFO drift)
                    val modulation = sin(phaseMod) * 2.5 // Very slow frequency sway
                    val freq1 = 55.0 + modulation // Deep sub-bass (A1 note)
                    val freq2 = 56.5 - modulation // Sliding detune
                    val freqHigh = 110.0 + sin(phaseMod * 2.5) * 6.0 // Mid frequency weeping air
                    
                    val sample = (
                        sin(phase * freq1) * 0.45 + 
                        sin(phase * freq2) * 0.45 + 
                        sin(phase * freqHigh) * 0.10 * sin(phaseMod * 0.3)
                    ) * 32767.0 * 0.45 // Lower master volume to be comfortably atmospheric
                    
                    buffer[i] = sample.toInt().coerceIn(-32768, 32767).toShort()
                    
                    phase += 2.0 * Math.PI / sampleRate
                    phaseMod += 2.0 * Math.PI / (sampleRate * 4.0) // Extremely slow LFO
                }
                
                try {
                    track.write(buffer, 0, buffer.size)
                } catch (e: Exception) {
                    break
                }
            }
            
            try {
                track.stop()
                track.release()
            } catch (e: Exception) {}
        }
    }

    fun stopSpookyAmbientMusic() {
        isPlaying = false
        playbackJob?.cancel()
        playbackJob = null
        try {
            audioTrack?.apply {
                if (state == AudioTrack.STATE_INITIALIZED) {
                    stop()
                    release()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping spooky music", e)
        }
        audioTrack = null
    }

    /**
     * Synthesizes and plays a terrifying rising screech or doom sweep immediately
     * when the gate transitions during registration or logging in.
     */
    @Suppress("DEPRECATION")
    fun playScarySweep() {
        scope.launch {
            val sampleRate = 22050
            val minSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = if (minSize > 0) minSize else 4096
            
            val track = try {
                AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM
                )
            } catch (e: Exception) {
                return@launch
            }
            
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                try { track.release() } catch (e: Exception) {}
                return@launch
            }

            try {
                track.play()
            } catch (e: Exception) {
                try { track.release() } catch (ex: Exception) {}
                return@launch
            }

            val buffer = ShortArray(bufferSize)
            var phase = 0.0
            var currentFreq = 42.0 // Starts deep like a monster rumble
            val freqStep = 18.0 // Rapid slide upwards
            
            for (chunk in 0..12) {
                if (!isActive) break
                for (i in buffer.indices) {
                    // Slower decay as the sweep progresses
                    val volumeEnvelope = (1.0 - (chunk.toDouble() / 15.0)).coerceIn(0.1, 1.0)
                    val sample = sin(phase * currentFreq) * volumeEnvelope * 0.65 * 32767.0
                    buffer[i] = sample.toInt().coerceIn(-32768, 32767).toShort()
                    
                    phase += 2.0 * Math.PI / sampleRate
                    currentFreq += freqStep / bufferSize
                }
                try {
                    track.write(buffer, 0, buffer.size)
                } catch (e: Exception) {
                    break
                }
            }
            
            try {
                track.stop()
                track.release()
            } catch (e: Exception) {}
        }
    }

    /**
     * Alternating dual heartbeats thumping at custom pace.
     * Perfect for illustrating intense anxiety or surprise when entering rooms in the dark.
     */
    @Suppress("DEPRECATION")
    fun playHeartbeat(times: Int = 2) {
        scope.launch {
            val sampleRate = 22050
            val minSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = if (minSize > 0) minSize else 2048
            
            val track = try {
                AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STREAM
                )
            } catch (e: Exception) {
                return@launch
            }
            
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                try { track.release() } catch(e: Exception) {}
                return@launch
            }

            try {
                track.play()
            } catch (e: Exception) {
                try { track.release() } catch (ex: Exception) {}
                return@launch
            }

            val buffer = ShortArray(bufferSize)
            
            repeat(times) {
                if (!isActive) return@launch
                // Thump 1
                var phase = 0.0
                for (step in 0..4) {
                    for (i in buffer.indices) {
                        val envelope = (1.0 - (step.toDouble() / 5.0))
                        val sample = sin(phase * 48.0) * envelope * 0.85 * 32767.0
                        buffer[i] = sample.toInt().coerceIn(-32768, 32767).toShort()
                        phase += 2.0 * Math.PI / sampleRate
                    }
                    try {
                        track.write(buffer, 0, buffer.size)
                    } catch (e: Exception) {
                        break
                    }
                }
                
                delay(140)
                
                // Thump 2
                phase = 0.0
                for (step in 0..4) {
                    for (i in buffer.indices) {
                        val envelope = (1.0 - (step.toDouble() / 5.0)) * 0.6
                        val sample = sin(phase * 42.0) * envelope * 0.85 * 32767.0
                        buffer[i] = sample.toInt().coerceIn(-32768, 32767).toShort()
                        phase += 2.0 * Math.PI / sampleRate
                    }
                    try {
                        track.write(buffer, 0, buffer.size)
                    } catch (e: Exception) {
                        break
                    }
                }
                
                delay(650)
            }
            
            try {
                track.stop()
                track.release()
            } catch (e: Exception) {}
        }
    }
}
