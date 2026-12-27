package com.sintoniagt.app.data.remote

/**
 * Único lugar donde se configuran el repositorio y la rama de GitHub que la app
 * usa para consultar `versiones.json` y abrir la página de Releases.
 */
object ConfiguracionGitHub {
    const val USUARIO = "LuisDev07"
    const val REPOSITORIO = "SintoniaGT"
    const val RAMA = "main"

    const val URL_VERSIONES =
        "https://raw.githubusercontent.com/$USUARIO/$REPOSITORIO/$RAMA/versiones.json"
    const val URL_ULTIMA_RELEASE =
        "https://github.com/$USUARIO/$REPOSITORIO/releases/latest"
}
