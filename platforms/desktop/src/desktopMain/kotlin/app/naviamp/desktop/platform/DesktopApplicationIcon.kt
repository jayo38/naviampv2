package app.naviamp.desktop.platform

import java.awt.Taskbar
import java.awt.Window
import javax.imageio.ImageIO

/** Applies Naviamp's packaged icon through the JVM Desktop/Dock API. */
fun configureDesktopApplicationIcon() {
    runCatching {
        if (!Taskbar.isTaskbarSupported()) return
        val taskbar = Taskbar.getTaskbar()
        if (!taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) return
        taskbar.iconImage = desktopApplicationIcon() ?: return
    }
}

/** Applies the packaged image to an individual AWT window, including Windows title-bar chrome. */
fun configureDesktopWindowIcon(window: Window) {
    // Fork: varios tamaños nítidos para que Windows no escale el icono (barra de título y tareas).
    val sized = listOf(16, 20, 24, 32, 40, 48, 64, 128, 256).mapNotNull { size ->
        runCatching {
            DesktopApplicationIconResource::class.java.classLoader
                .getResource("icons/nazmo-$size.png")
                ?.let(ImageIO::read)
        }.getOrNull()
    }
    if (sized.isNotEmpty()) window.iconImages = sized
    else desktopApplicationIcon()?.let(window::setIconImage)
}

internal fun desktopApplicationIcon() = runCatching {
    val iconUrl = DesktopApplicationIconResource::class.java.classLoader
        .getResource("icons/naviamp.png")
        ?: return@runCatching null
    ImageIO.read(iconUrl)
}.getOrNull()

private object DesktopApplicationIconResource
