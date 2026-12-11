package app.naviamp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import app.naviamp.domain.settings.DefaultSplitPaneBackgroundOpacityPercent
import app.naviamp.domain.settings.WideNowPlayingLayout
import app.naviamp.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

enum class NaviampPlayerPanelLayout { Adaptive, Standalone, Full }

internal fun supportsPlayerWorkspace(width: Float, height: Float): Boolean = width >= 900f && height >= 480f
internal fun readableSurfaceColor(
    colors: NaviampColors,
    opacity: Float = DefaultSplitPaneBackgroundOpacityPercent / 100f,
) =
    colors.background.copy(alpha = opacity.coerceIn(0f, 1f))

/** One bounded reading surface for every host and for either workspace pane. */
@Composable
internal fun NaviampReadableContent(
    colors: NaviampColors,
    keepDarkSurface: Boolean = false,
    surfaceOpacity: Float = DefaultSplitPaneBackgroundOpacityPercent / 100f,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val surface = if (keepDarkSurface || maxWidth >= 900.dp) {
            readableSurfaceColor(colors, surfaceOpacity)
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        }
        Box(Modifier.widthIn(max = 1120.dp).fillMaxSize()
            .background(surface).padding(12.dp)) { content() }
    }
}

@Composable
internal fun NaviampPlayerWorkspace(
    wide: Boolean,
    layout: WideNowPlayingLayout,
    onLayoutChanged: (WideNowPlayingLayout) -> Unit,
    player: @Composable (NaviampPlayerPanelLayout) -> Unit,
    browser: @Composable () -> Unit,
) {
    if (!wide) {
        player(NaviampPlayerPanelLayout.Adaptive)
        return
    }
    // Fork (Nazmo): sin barra de "Reproductor completo / Vista dividida"; el reproductor llega hasta arriba
    // y en la esquina hay una burbuja negra para agrandar o volver a la vista dividida.
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
        val next = if (layout == WideNowPlayingLayout.Split) WideNowPlayingLayout.Full else WideNowPlayingLayout.Split
        if (layout == WideNowPlayingLayout.Full) {
            Box(Modifier.fillMaxSize().testTag("full-player")) { player(NaviampPlayerPanelLayout.Full) }
        } else {
            // Fork: contenido a la izquierda y reproductor a la derecha.
            Row(Modifier.fillMaxSize()) {
                Box(
                    Modifier.weight(2f).fillMaxHeight().padding(start = 4.dp).testTag("browser-pane"),
                ) { browser() }
                Box(Modifier.weight(1f).fillMaxHeight().testTag("docked-player")) { player(NaviampPlayerPanelLayout.Standalone) }
            }
        }
        val label = stringResource(if (next == WideNowPlayingLayout.Full) Res.string.player_full_view else Res.string.player_split_view)
        androidx.compose.material3.IconButton(
            onClick = { onLayoutChanged(next) },
            modifier = Modifier
                // Fork (Nazmo): globito arriba a la izquierda del reproductor (en vista dividida, el reproductor
                // ocupa el tercio derecho, así que el globito empieza a 2/3 del ancho).
                .align(Alignment.TopStart)
                .padding(start = if (layout == WideNowPlayingLayout.Split) maxWidth * 2f / 3f + 10.dp else 10.dp, top = 10.dp)
                .size(36.dp)
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f), androidx.compose.foundation.shape.CircleShape),
        ) {
            androidx.compose.material3.Icon(
                if (layout == WideNowPlayingLayout.Full) NaviampIcons.ExitFullscreen else NaviampIcons.Fullscreen,
                contentDescription = label,
                tint = NaviampColors.Dark.primaryText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
