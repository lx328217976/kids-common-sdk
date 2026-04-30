package com.lx.kids.sdk.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * TTS 语音管理器
 * 所有 App 统一使用，支持中文朗读
 *
 * 用法：
 *   TtsManager.init(context)
 *   TtsManager.speak("你好，小朋友！")
 *   TtsManager.stop()
 *   TtsManager.release() // 在 Activity/Fragment onDestroy 时调用
 */
object TtsManager {

    private val TAG = "KidsTts"
    private var tts: TextToSpeech? = null
    private var isReady = false

    fun init(context: Context, onReady: (() -> Unit)? = null) {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.CHINESE)
                isReady = result != TextToSpeech.LANG_MISSING_DATA
                    && result != TextToSpeech.LANG_NOT_SUPPORTED
                if (isReady) {
                    tts?.setSpeechRate(0.9f)  // 稍慢语速，适合儿童
                    tts?.setPitch(1.1f)        // 稍高音调，更活泼
                    Log.d(TAG, "TTS 初始化成功")
                    onReady?.invoke()
                } else {
                    Log.w(TAG, "TTS 不支持中文")
                }
            } else {
                Log.e(TAG, "TTS 初始化失败，status=$status")
            }
        }
    }

    fun speak(
        text: String,
        utteranceId: String = "kids_tts",
        onDone: (() -> Unit)? = null
    ) {
        if (!isReady || tts == null) {
            Log.w(TAG, "TTS 未就绪，跳过朗读：$text")
            return
        }
        onDone?.let {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { it.invoke() }
                override fun onError(utteranceId: String?) {}
            })
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    val isInitialized: Boolean get() = isReady
}

