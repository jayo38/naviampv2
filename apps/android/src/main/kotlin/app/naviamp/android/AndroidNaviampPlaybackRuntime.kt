package app.naviamp.android

import android.content.Context
import android.content.Intent
import android.app.ForegroundServiceStartNotAllowedException
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import app.naviamp.presentation.NaviampCore
import app.naviamp.presentation.NaviampCoreExternalPlaybackBridge

/** Process-local handoff between the mounted Core owner and Android's service lifecycle. */
object AndroidNaviampPlaybackRuntime {
    @Volatile
    private var activeBridge: NaviampCoreExternalPlaybackBridge? = null

    fun install(bridge: NaviampCoreExternalPlaybackBridge) {
        activeBridge = bridge
    }

    fun uninstall(bridge: NaviampCoreExternalPlaybackBridge) {
        if (activeBridge === bridge) activeBridge = null
    }

    fun bridge(): NaviampCoreExternalPlaybackBridge? = activeBridge
}

/**
 * Keeps Android's foreground service aligned with Core's external-playback retention decision.
 * Nazmo (v48): la decision vive en el runtime de la app (sobrevive a la Activity); aqui solo se
 * avisa de si la app esta visible, para reintentar un arranque que Android rechazo en segundo plano.
 */
@Composable
fun AndroidNaviampPlaybackLifecycle(core: NaviampCore, lifecycle: Lifecycle) {
    val context = LocalContext.current.applicationContext
    val coordinator = remember(context) { AndroidNaviampApplicationRuntime.get(context).playbackServiceLifecycle }
    DisposableEffect(lifecycle, coordinator) {
        val observer = LifecycleEventObserver { _, _ ->
            coordinator.visibilityChanged(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
        }
        lifecycle.addObserver(observer)
        coordinator.visibilityChanged(lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
        onDispose {
            lifecycle.removeObserver(observer)
            coordinator.visibilityChanged(false)
        }
    }
}

/** Translate Android's background-start restriction into a shared, retryable native result. */
internal fun Context.startNaviampPlaybackService(): Boolean = try {
    startForegroundService(AndroidNaviampPlaybackService.foregroundStartIntent(this))
    true
} catch (error: IllegalStateException) {
    if (Build.VERSION.SDK_INT < 31 || error !is ForegroundServiceStartNotAllowedException) throw error
    Log.w("NaviampPlaybackService", "Android deferred the playback foreground-service start")
    false
}

internal fun Context.naviampPlaybackServiceIntent(action: String): Intent =
    Intent(this, AndroidNaviampPlaybackService::class.java).setAction(action)
