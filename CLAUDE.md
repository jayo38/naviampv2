# Nazmo — instrucciones para Claude

Nazmo es un fork personal de **Naviamp** (goosepod/naviamp, GPL-3.0), con aspecto y comportamiento
tipo Spotify, pensado para un servidor casero con Navidrome.
Nombre: "Na" (Naviamp, tributo a goosepod) + "zmo". **Dar siempre el crédito a goosepod.**

- **Repo:** https://github.com/jayo38/naviampv2 (rama `main`). **Público.**
- **Base:** goosepod/naviamp, tag estable más reciente (ahora `v2.13.0`).
- El código de este repo es el heredado del fork; **los cambios de Nazmo no se editan aquí**, van en el workflow.
- El registro de cambios (`PENDIENTES.md`), los parches sueltos y las versiones antiguas del workflow
  están en la carpeta local del usuario, no en el repo.

## Cómo está montado

Todo Nazmo cabe en un único workflow: `.github/workflows/build-mi-apk.yml` (en Actions, "Nazmo · vNN").
Lleva dentro, en base64:

- el **parche** (`git diff` sobre goosepod/naviamp, gzip), repetido en el job de Android y en el de Windows;
- los **iconos** (dos tar.gz: Android y escritorio);
- la **clave de firma** fija de depuración, para que las versiones se instalen encima sin desinstalar.

Jobs: `check` (calcula `rtag = vX.Y.Z-nz.NNN`) → `android` (`nazmo.apk`) y `windows` (`Nazmo-…`) → `release`
(`gh release create --latest`). La etiqueta `ForkBuild.Tag` (`__NAZMO_TAG__`) se sustituye por la `rtag`
en un paso aparte.

- **No metas `${{ }}` en los pasos que llevan el base64**: GitHub limita las expresiones a 21000 caracteres.
- Se sube **siempre** con el nombre `build-mi-apk.yml` (otro nombre crea un workflow nuevo y rompe la numeración).
- Cada día a las 4:23 UTC comprueba si hay versión nueva del original; "Run workflow" fuerza la compilación.

## Flujo para una versión nueva

1. Clonar goosepod/naviamp en el tag base (fuera de este repo) y aplicar el último parche;
   `git add -N` de los archivos nuevos.
2. Editar el Kotlin/Compose (`core/ui`, `core/presentation`, `core/domain`, `apps/android`, `apps/desktop`,
   `platforms/desktop`; lo añadido está en los objetos `Fork*`).
3. `git diff > mios-vNN.patch` y comprobar con `git apply --check` sobre un clon limpio.
4. Regenerar el workflow con `regenerar_workflow.py` (carpeta local).
5. **Preguntar "¿subo la vNN?" y esperar el sí.**
6. Copiar el workflow aquí, commit, push a `main` y lanzar:
   `gh api -X POST repos/jayo38/naviampv2/actions/workflows/build-mi-apk.yml/dispatches -f ref=main`
7. Vigilar la compilación; si falla, leer las líneas `e: …` del log, corregir y relanzar.
8. Pasar los enlaces directos del APK y del `.exe` desde `releases/latest` y actualizar la carpeta local.

No se compila en local (falta JDK/SDK): la verificación real es GitHub Actions. Antes de subir, revisar que
el parche aplica, que llaves y paréntesis cuadran, y los imports.

## Reglas (obligatorias)

- **Antes de cada `git push` pregunta "¿subo la vNN?"** y espera el sí.
- **Nunca borres ni edites Releases, tags ni archivos** sin permiso explícito.
- **Nunca pongas en este repo público** la URL del servidor, usuarios, contraseñas, tokens ni claves.
- Habla en **español**, paso a paso, con enlaces y botones concretos. Textos y botones grandes: el usuario
  trabaja mucho desde el móvil y tiene problemas de vista.
- Agrupa los cambios por versión (cada compilación tarda 10–15 min). Cada workflow lleva su número
  (`name: Nazmo · vNN`) e incluye todo lo anterior.
- Los cambios valen para **móvil y PC**, salvo que sean claramente de uno solo.
- Quiere el resultado, no la teoría. Si algo es ambiguo, preguntas cortas y concretas antes de compilar.
