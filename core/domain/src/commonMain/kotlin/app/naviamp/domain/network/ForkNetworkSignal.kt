package app.naviamp.domain.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Fork (Nazmo): aviso de red del sistema (en Android, ConnectivityManager). Cada cambio sube
 * [events], y la comprobación de conexión reacciona al momento en vez de esperar a la siguiente vuelta.
 */
object ForkNetworkSignal {
    private val mutableEvents = MutableStateFlow(0)
    val events: StateFlow<Int> = mutableEvents

    /** null = el sistema no ha dicho nada (PC); true/false = hay o no hay red. */
    @kotlin.concurrent.Volatile
    var available: Boolean? = null
        private set

    fun report(available: Boolean) {
        this.available = available
        mutableEvents.value = mutableEvents.value + 1
    }
}
