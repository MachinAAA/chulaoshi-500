package com.chjzh.quiz.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.chjzh.quiz.R

/** 应用内自带合成音效（res/raw/sfx_correct.wav、sfx_wrong.wav），可在主页关闭。 */
object SoundFx {
    private var pool: SoundPool? = null
    private var correctId = 0
    private var wrongId = 0
    private var ready = false

    fun init(ctx: Context) {
        if (pool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val p = SoundPool.Builder().setMaxStreams(2).setAudioAttributes(attrs).build()
        p.setOnLoadCompleteListener { _, _, status -> if (status == 0) ready = true }
        correctId = p.load(ctx.applicationContext, R.raw.sfx_correct, 1)
        wrongId = p.load(ctx.applicationContext, R.raw.sfx_wrong, 1)
        pool = p
    }

    fun playCorrect(enabled: Boolean) {
        if (enabled && ready) pool?.play(correctId, 0.9f, 0.9f, 1, 0, 1f)
    }

    fun playWrong(enabled: Boolean) {
        if (enabled && ready) pool?.play(wrongId, 0.8f, 0.8f, 1, 0, 1f)
    }
}
