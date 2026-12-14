package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FlcoSoundEffects {
    private const val PREFS_NAME = "flco_sound_prefs"
    private const val KEY_SOUND_ENABLED = "ui_sound_enabled"
    private const val MIN_CLICK_GAP_MS = 45L

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    @Volatile
    private var initialized = false
    @Volatile
    private var soundPool: SoundPool? = null
    @Volatile
    private var clickSoundId: Int = 0
    @Volatile
    private var successSoundId: Int = 0
    @Volatile
    private var clickLoaded = false
    @Volatile
    private var successLoaded = false
    @Volatile
    private var lastClickAtMs: Long = 0L

    fun init(context: Context) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _soundEnabled.value = prefs.getBoolean(KEY_SOUND_ENABLED, true)

        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()

            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    when (sampleId) {
                        clickSoundId -> clickLoaded = true
                        successSoundId -> successLoaded = true
                    }
                }
            }

            clickSoundId = pool.load(appContext, R.raw.sfx_click, 1)
            successSoundId = pool.load(appContext, R.raw.sfx_success, 1)
            soundPool = pool
            initialized = true
        }
    }

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        _soundEnabled.value = enabled
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SOUND_ENABLED, enabled)
            .apply()
        if (enabled) {
            playClick(forceBypassCooldown = true)
        }
    }

    fun playClick(forceBypassCooldown: Boolean = false) {
        if (!_soundEnabled.value) return
        val pool = soundPool ?: return
        if (!clickLoaded || clickSoundId == 0) return
        val now = System.currentTimeMillis()
        if (!forceBypassCooldown && now - lastClickAtMs < MIN_CLICK_GAP_MS) return
        lastClickAtMs = now
        pool.play(clickSoundId, 0.72f, 0.72f, 1, 0, 1.0f)
    }

    fun playSuccess() {
        if (!_soundEnabled.value) return
        val pool = soundPool ?: return
        if (!successLoaded || successSoundId == 0) return
        pool.play(successSoundId, 0.85f, 0.85f, 2, 0, 1.0f)
    }
}

/**
 * Observes pointer-up events within touchSlop without consuming any events,
 * playing a crisp UI click sound on taps while staying silent during drags/scrolls.
 */
fun Modifier.observeTapSound(): Modifier = this.pointerInput(Unit) {
    val touchSlopSq = viewConfiguration.touchSlop * viewConfiguration.touchSlop
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val startPos = down.position
        var movedBeyondSlop = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull { it.id == down.id }
            if (change == null || !change.pressed) {
                if (!movedBeyondSlop && change != null && change.changedToUpIgnoreConsumed()) {
                    FlcoSoundEffects.playClick()
                }
                break
            }
            val delta = change.position - startPos
            if (delta.getDistanceSquared() > touchSlopSq) {
                movedBeyondSlop = true
            }
        }
    }
}
