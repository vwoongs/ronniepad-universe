package com.example.ronniepad.data.npcs

import com.example.ronniepad.R
import com.example.ronniepad.data.catalog.OrderChatTemplate
import com.example.ronniepad.model.NpcInfo

/**
 * Carpeta dedicada exclusivamente para personajes extra / NPCs de Ronniepad.
 *
 * CÓMO AÑADIR UN NUEVO NPC SIN ROMPER EL CÓDIGO:
 * 1. Coloca su imagen PNG dentro de: app/src/main/res/drawable/ (usa minúsculas, números y `_`, ej. `img_npc_sora.png`).
 * 2. Añade un nuevo `NpcInfo(...)` a la lista `extraNpcs` de abajo con un `id` único.
 * 3. Define su color base en `CharacterMasterColors.npcBaseColorsHex` (en `ui/theme/CharacterMasterColors.kt`)
 *    o directamente en `signatureColorHex` del `NpcInfo` para editarlo fácil en un solo lugar.
 * 4. (Opcional) Añade una plantilla en `extraNpcOrderTemplates` si quieres que también aparezca en "Pedidos con Amor ♡".
 * 5. Automáticamente aparecerá disponible en el Editor de Capítulos, Myworld (Admin Studio) y Pedidos.
 */
object ExtraNpcsCatalog {
    val extraNpcs: List<NpcInfo> = listOf(
        NpcInfo(
            id = "sora",
            name = "Sora",
            role = "NPC • Cafetería Nocturna",
            avatarRes = R.drawable.img_npc_mika,
            vnSpriteRes = R.drawable.img_expr_neutral,
            bannerRes = R.drawable.img_study_jasper,
            signatureColorHex = com.example.ronniepad.ui.theme.CharacterMasterColors.npcBaseColorHex("sora", 0xFF7B8CDEL),
            bio = "Barista amable de la esquina que siempre guarda té caliente para Ronnie."
        ),
        NpcInfo(
            id = "noel",
            name = "Noel",
            role = "NPC • Estudio de Fotografía",
            avatarRes = R.drawable.img_npc_elliot,
            vnSpriteRes = R.drawable.img_expr_surprised,
            bannerRes = R.drawable.img_jasper_banner,
            signatureColorHex = com.example.ronniepad.ui.theme.CharacterMasterColors.npcBaseColorHex("noel", 0xFF5FA896L),
            bio = "Fotógrafo freelance que captura los momentos especiales del barrio."
        )
    )

    val extraNpcOrderTemplates: List<OrderChatTemplate> = listOf(
        OrderChatTemplate(
            id = "chat_sora_tea",
            requesterId = "sora",
            isLoveInterest = false,
            requestMessage = "¡Buenas noches, Ronnie! Hoy llegaron clientes tarde a la cafetería, ¿tendrás algo rico?",
            ronnieReplyMessage = "¡Claro, Sora! Espero que esto ayude en tu turno ♡",
            preferredChainIds = listOf("baking", "study"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),
        OrderChatTemplate(
            id = "chat_noel_photo",
            requesterId = "noel",
            isLoveInterest = false,
            requestMessage = "¡Hey Ronnie! Estoy montando una sesión estética, ¿tienes estos props en tu tablero?",
            ronnieReplyMessage = "¡Aquí tienes, Noel! Quiero ver las fotos luego ✨",
            preferredChainIds = listOf("art", "collectibles"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        )
    )
}
