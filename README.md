# Nazmo

Nazmo es mi versión personal de **[Naviamp](https://github.com/goosepod/naviamp)**, el reproductor de música para servidores Navidrome y Jellyfin creado por **goosepod**. La hice para mí, para que se parezca lo más posible a Spotify y encaje con mi servidor de música casero. Si a alguien le sirve, puede descargarla libremente.

## El nombre

Nazmo mezcla **Na**viamp con Da**zmo**:

- **Na** viene de *Naviamp*. Lo he mantenido como **tributo** a su autor: todo el trabajo de verdad es suyo, yo solo he cambiado detalles a mi gusto.
- **zmo** viene de *Dazmo*, un juego de palabras con mi nombre y el de mi hermana.

## Qué cambia respecto al original

- **Barra inferior con 4 botones**, como Spotify: Inicio · Buscar · Tu biblioteca · Ajustes.
- **Accesos rápidos en Ajustes** a Descargas, Biblioteca y Radio, más un botón de Descargas en Inicio.
- **Colores Spotify**: fondo negro `#121212` y acentos verdes `#1DB954`. El botón de play, la barra de progreso, la canción que suena y los favoritos van en verde.
- **"Recientes" en Inicio**: radios y listas mezcladas, ordenadas por último uso, en una rejilla de 2 columnas × 4 filas.
- **Listas de Inicio compactas**: "Reproducido recientemente" y "Más como tus escuchas recientes" muestran unas 4 canciones y se desplazan por dentro.
- **Buscar**: primero las canciones, después artistas y álbumes. Además guarda las **búsquedas recientes**.
- **Listas de reproducción**: cada canción muestra su **carátula** en vez del número. Para reordenar hay que **mantener pulsado** y arrastrar, así no se mueve nada sin querer.
- **El botón Atrás del móvil** vuelve a Inicio (o a Ajustes) en vez de cerrar la app.
- **Ajustes por defecto a mi gusto**: fundido de 5 s, letras de LRCLIB y canciones similares activadas, etc.
- **Icono y nombre propios** para no confundirla con la app oficial.

## Descargar

Ve a **[Releases](../../releases)** y descarga:

- **Android:** `nazmo.apk`
- **Windows:** el instalador `.msi` / `.exe` o el `.zip`, cuando estén incluidos.

En Android, la primera vez tendrás que permitir "instalar apps de origen desconocido". Las versiones nuevas se instalan **encima** de la anterior, sin desinstalar nada.

## Cómo se actualiza

Esto va solo: cada día GitHub mira si goosepod ha publicado una versión estable nueva de Naviamp. Si la hay, le aplica mis cambios, compila y la publica en Releases. La app avisa de que hay una actualización y lleva a la página de descarga.

## Licencia y créditos

- Todo el mérito del reproductor es de **[goosepod/naviamp](https://github.com/goosepod/naviamp)**. Si te gusta, apoya el proyecto original.
- Nazmo mantiene la misma licencia, **GPL-3.0** (ver [LICENSE](LICENSE)). El código está aquí, público, como pide la licencia.
- Nazmo no es una app oficial ni está respaldada por el autor original.
