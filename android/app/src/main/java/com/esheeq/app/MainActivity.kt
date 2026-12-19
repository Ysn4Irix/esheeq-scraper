package com.esheeq.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.esheeq.app.data.repository.ThemeManager
import com.esheeq.app.ui.navigation.EsheeqNavGraph
import com.esheeq.app.ui.theme.EsheeqTheme
import com.esheeq.app.ui.util.LocalIsTv
import com.esheeq.app.ui.util.isAndroidTv

class MainActivity : ComponentActivity() {

    /**
     * Optional hook allowing active playback screen to intercept TV remote D-pad and media keys
     * even when focus resides inside an embedded PlayerView or WebView iframe.
     */
    var tvKeyEventHandler: ((KeyEvent) -> Boolean)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val isTvDevice = isAndroidTv()
        requestedOrientation = if (isTvDevice) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val isTv = remember { isTvDevice }
            val themeMode by ThemeManager.themeModeState.collectAsState()
            EsheeqTheme(themeMode = themeMode) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                    LocalIsTv provides isTv
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = EsheeqTheme.colors.bg
                    ) {
                        EsheeqNavGraph()
                    }
                }
            }
        }
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val handler = tvKeyEventHandler
        if (handler != null && handler(event)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onStop() {
        super.onStop()
        val inPip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            isInPictureInPictureMode
        } else false
        if (!inPip) {
            flushAudioOutput(this)
        }
    }

    override fun onDestroy() {
        tvKeyEventHandler = null
        super.onDestroy()
        flushAudioOutput(this)
    }

    companion object {
        fun flushAudioOutput(context: Context) {
            try {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                    val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                        .setAudioAttributes(audioAttributes)
                        .build()
                    audioManager.requestAudioFocus(focusRequest)
                    audioManager.abandonAudioFocusRequest(focusRequest)
                } else {
                    @Suppress("DEPRECATION")
                    audioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    @Suppress("DEPRECATION")
                    audioManager.abandonAudioFocus(null)
                }
            } catch (_: Exception) {}
        }
    }
}
