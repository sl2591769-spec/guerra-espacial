package com.nayher.galaga.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import kotlin.math.PI
import kotlin.math.sin

/** Synthesized arcade effects and a small original looping chiptune. */
class GameAudio {
    private val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
    @Volatile var effectsEnabled: Boolean = true
    private var musicTrack: AudioTrack? = null
    fun shot() { if (effectsEnabled) tone.startTone(ToneGenerator.TONE_PROP_BEEP, 45) }
    fun explosion() { if (effectsEnabled) tone.startTone(ToneGenerator.TONE_PROP_NACK, 110) }
    fun pickup() { if (effectsEnabled) tone.startTone(ToneGenerator.TONE_PROP_ACK, 90) }
    fun startMusic() {
        if (musicTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) return
        stopMusic()
        val sampleRate=22050
        val notes=intArrayOf(440,523,659,523,392,494,587,494,349,440,523,440,392,494,587,659)
        val noteSamples=sampleRate/4
        val pcm=ShortArray(noteSamples*notes.size)
        notes.forEachIndexed { index,hz ->
            for(i in 0 until noteSamples) {
                val t=i.toDouble()/sampleRate
                val envelope=minOf(1.0,i/180.0,(noteSamples-i)/500.0).coerceAtLeast(0.0)
                val wave=sin(2.0*PI*hz*t)+sin(2.0*PI*hz*2.0*t)*.22
                pcm[index*noteSamples+i]=(wave*envelope*5200).toInt().toShort()
            }
        }
        val track=AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(pcm.size*2).setTransferMode(AudioTrack.MODE_STATIC).build()
        track.write(pcm,0,pcm.size); track.setLoopPoints(0,pcm.size,-1)
        musicTrack=track; track.setVolume(.22f); track.play()
    }
    fun stopMusic() {
        musicTrack?.let { track ->
            try { track.pause() } catch (_: IllegalStateException) { }
            try { track.stop() } catch (_: IllegalStateException) { }
            track.release()
        }
        musicTrack=null
    }
    fun release() { stopMusic(); tone.release() }
}
