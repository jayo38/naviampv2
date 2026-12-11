package app.naviamp.ui

/**
 * Fork (Nazmo): etiqueta de la Release con la que se compiló (p. ej. "v2.13.0-nz.012").
 * El workflow la escribe antes de compilar; así el aviso de actualización funciona igual en el
 * móvil y en el PC, comparando con las Releases de jayo38/nazmo.
 */
internal object ForkBuild {
    const val Tag = "__NAZMO_TAG__"

    fun versionOr(fallback: String): String = if (Tag.startsWith("__")) fallback else Tag
}
