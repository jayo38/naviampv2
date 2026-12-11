package app.naviamp.presentation

/**
 * Fork (Nazmo): comprobación ligera de que el servidor sigue respondiendo con la sesión ya abierta.
 * Si deja de responder (o se va la red), la app pasa sola a "sin conexión" con lo descargado y
 * vuelve a conectarse sola cuando el servidor regresa.
 */
internal object ForkServerProbe {
    /** Devuelve false solo si el servidor no se alcanza (red, DNS, tiempo agotado, 5xx). */
    var probe: (suspend () -> Boolean)? = null

    const val IntervalMillis = 8_000L
    const val TimeoutMillis = 6_000L

    /** Fallos seguidos antes de pasar a sin conexión (evita saltos por un corte de un segundo). */
    const val MissesBeforeOffline = 2
}
