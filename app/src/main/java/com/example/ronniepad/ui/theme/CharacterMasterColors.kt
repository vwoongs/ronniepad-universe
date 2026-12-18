package com.example.ronniepad.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.ronniepad.data.local.ThemeAppearancePrefs
import com.example.ronniepad.model.AffinityDialogueRank
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.CompanionProgressDoc
import com.example.ronniepad.model.NpcInfo

/**
 * ============================================================================
 * SECCIÓN MÁSTER DE COLORES BASE (CHICOS, NPCS Y EXTRAS)
 * ============================================================================
 * Edita aquí de forma sencilla el color hexadecimal (`0xFFRRGGBB`) de cada
 * personaje. Estos colores aplican por defecto a:
 *  - Botones resaltados, chips activos y tarjetas de diálogo/VN
 *  - Perfiles, banners, barras de afinidad y detalles en Myworld
 *  - Pedidos con Amor, habitación, barra superior y temas de los chicos
 *
 * REGLA DE DESBLOQUEO IN-GAME (Solo chicos principales):
 * Cuando el jugador completa la Ruta Verdadera (`trueRouteCompleted == true`)
 * Y alcanza el nivel máximo de rango de afinidad (Nv. 12 - Obsesionado) con
 * un chico, podrá personalizar el color de ese chico desde Ajustes, lo cual
 * sobrescribe temporalmente su color base en toda la app (restaurable).
 *
 * NPCS Y EXTRAS:
 * Todo NPC base (`mika`, `elliot`, `clara`) y todo extra (`sora`, `noel`, etc.)
 * tiene su color base editable aquí. Si añades un nuevo NPC/extra en
 * `ExtraNpcsCatalog.kt`, agrega su entrada en `npcBaseColorsHex` abajo (o usa
 * `signatureColorHex` directamente en su `NpcInfo`, y el sistema lo leerá).
 */
object CharacterMasterColors {
    val REQUIRED_AFFINITY_FOR_CUSTOM_COLOR: Long = AffinityDialogueRank.OBSESIONADO.minLevel.toLong()

    /** Colores base de los 6 chicos principales (formato 0xFFRRGGBB). */
    val boyBaseColorsHex: Map<String, Long> = linkedMapOf(
        "jasper" to 0xFF8B5CF6L,   // Morado
        "johannes" to 0xFFD6B48FL, // Beige cálido
        "june" to 0xFF4CAF7DL,     // Verde matcha
        "jiwan" to 0xFF9CA3AFL,    // Plateado lunar
        "dante" to 0xFF4F7CACL,    // Azul zafiro
        "jt" to 0xFFE06D6DL        // Rojo rubí
    )

    /**
     * Colores base de TODOS los NPCs y personajes extras (formato 0xFFRRGGBB).
     * Incluye los NPCs base (`mika`, `elliot`, `clara`) y los extras de
     * `ExtraNpcsCatalog.kt` (`sora`, `noel`, y cualquier otro que crees).
     */
    val npcBaseColorsHex: Map<String, Long> = linkedMapOf(
        "mika" to 0xFFE887A7L,   // Mika • Repostería Cozy (Rosa pastel)
        "elliot" to 0xFF6B9AC4L, // Elliot • Librería del Barrio (Azul librero)
        "clara" to 0xFF7CB88FL,  // Clara • Floristería Pastel (Verde botánico)
        "sora" to 0xFF7B8CDEL,   // Sora • Cafetería Nocturna (Índigo nocturno)
        "noel" to 0xFF5FA896L    // Noel • Estudio de Fotografía (Verde azulado)
    )

    fun boyBaseColorHex(boyId: String): Long =
        boyBaseColorsHex[boyId] ?: 0xFFC06C9BL

    fun boyBaseColor(boyId: String): Color =
        Color(boyBaseColorHex(boyId))

    fun npcBaseColorHex(npcId: String, fallbackHex: Long = 0xFFC06C9BL): Long =
        npcBaseColorsHex[npcId] ?: fallbackHex

    fun npcBaseColor(npcId: String, fallbackHex: Long = 0xFFC06C9BL): Color =
        Color(npcBaseColorHex(npcId, fallbackHex))

    fun isBoyCustomColorUnlocked(progress: CompanionProgressDoc?): Boolean {
        if (progress == null) return false
        return progress.trueRouteCompleted && progress.affinityLevel >= REQUIRED_AFFINITY_FOR_CUSTOM_COLOR
    }

    fun resolvedBoyColorArgb(
        boyId: String,
        appearance: ThemeAppearancePrefs,
        companionsProgress: Map<String, CompanionProgressDoc>
    ): Long {
        val customArgb = appearance.boyCustomColorsArgb[boyId]
        val prog = companionsProgress[boyId]
        return if (customArgb != null && isBoyCustomColorUnlocked(prog)) {
            customArgb
        } else {
            boyBaseColorHex(boyId)
        }
    }

    fun resolvedBoyColorsMap(
        appearance: ThemeAppearancePrefs,
        companionsProgress: Map<String, CompanionProgressDoc>
    ): Map<String, Color> = boyBaseColorsHex.keys.associateWith { boyId ->
        Color(resolvedBoyColorArgb(boyId, appearance, companionsProgress))
    }
}

@Composable
fun CompanionInfo.effectiveColor(): Color =
    LocalRonniepadBoyColors.current[id] ?: signatureColor

fun NpcInfo.effectiveColor(): Color =
    CharacterMasterColors.npcBaseColor(id, signatureColorHex)
