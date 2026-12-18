package com.example.ronniepad.data.catalog

import com.example.ronniepad.data.npcs.ExtraNpcsCatalog
import com.example.ronniepad.model.LoveOrderDoc
import kotlin.random.Random

/**
 * Plantilla base extensible para chats de "Pedidos con Amor ♡".
 * Puedes editar los textos existentes o añadir nuevas plantillas a `templates` en el futuro.
 */
data class OrderChatTemplate(
    val id: String,
    val requesterId: String,
    val isLoveInterest: Boolean,
    val requestMessage: String,
    val ronnieReplyMessage: String,
    val preferredChainIds: List<String>,
    val itemCount: Int = 2,
    val minTier: Int = 1,
    val maxTier: Int = 2
)

object OrdersChatCatalog {

    val templates: List<OrderChatTemplate> = listOf(
        // --- INTERESES AMOROSOS (Pedidos Especiales -> Moneda especial del chico + Afinidad) ---
        OrderChatTemplate(
            id = "chat_jasper_night",
            requesterId = "jasper",
            isLoveInterest = true,
            requestMessage = "Oye... estoy compilando un proyecto tarde. ¿No tendrás algo interesante por ahí?",
            ronnieReplyMessage = "¡Aquí tienes para tu maratón nocturno! Descansa un poquito también ♡",
            preferredChainIds = listOf("gaming", "music"),
            itemCount = 2,
            minTier = 1,
            maxTier = 3
        ),
        OrderChatTemplate(
            id = "chat_jasper_retro",
            requesterId = "jasper",
            isLoveInterest = true,
            requestMessage = "Encontré una playlist vieja y me faltan un par de cosas para el setup. ¿Me ayudas?",
            ronnieReplyMessage = "¡Listo! Sabía que esto combinaría perfecto con tu escritorio ♡",
            preferredChainIds = listOf("music", "collectibles"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),
        OrderChatTemplate(
            id = "chat_johannes_anime",
            requesterId = "johannes",
            isLoveInterest = true,
            requestMessage = "Ronnie ♡ Estoy ordenando mi vitrina de recuerdos... ¿tendrás algo lindo para completarla?",
            ronnieReplyMessage = "¡Con todo mi cariño, Johannes! Va a verse preciosa tu colección ♡",
            preferredChainIds = listOf("collectibles", "fashion"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),
        OrderChatTemplate(
            id = "chat_johannes_tea",
            requesterId = "johannes",
            isLoveInterest = true,
            requestMessage = "Pensé en preparar una tarde dulce para los dos... ¿me consigues estos detallitos?",
            ronnieReplyMessage = "¡Claro que sí! Qué emoción pasar la tarde juntos ♡",
            preferredChainIds = listOf("baking", "collectibles"),
            itemCount = 2,
            minTier = 1,
            maxTier = 3
        ),
        OrderChatTemplate(
            id = "chat_june_calm",
            requesterId = "june",
            isLoveInterest = true,
            requestMessage = "Buenas, Ronnie. ¿Podrías conseguirme algo relajante para mi escritorio?",
            ronnieReplyMessage = "Aquí está todo listo para que disfrutes un momento tranquilo, June ♡",
            preferredChainIds = listOf("skincare", "baking"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),
        OrderChatTemplate(
            id = "chat_jiwan_moon",
            requesterId = "jiwan",
            isLoveInterest = true,
            requestMessage = "Hola... no quería molestarte, pero si tienes esto en tu tablero me ayudaría mucho ♡",
            ronnieReplyMessage = "¡Nunca molestas, Jiwan! Me alegra muchísimo poder ayudarte ♡",
            preferredChainIds = listOf("fashion", "skincare"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),
        OrderChatTemplate(
            id = "chat_dante_challenge",
            requesterId = "dante",
            isLoveInterest = true,
            requestMessage = "Veamos si eres tan rápida como dices, princesa. Consígueme estos artículos y te recompensaré.",
            ronnieReplyMessage = "¡Reto superado, Dante! Espero que estén a la altura ♡",
            preferredChainIds = listOf("art", "fashion"),
            itemCount = 2,
            minTier = 1,
            maxTier = 3
        ),
        OrderChatTemplate(
            id = "chat_jt_pages",
            requesterId = "jt",
            isLoveInterest = true,
            requestMessage = "¡Hey Ronnie! Estoy cerrando un capítulo romántico y necesito un poco de inspiración cálida ♡",
            ronnieReplyMessage = "¡Aquí tienes, J.T.! Quiero leer ese capítulo en cuanto esté listo ♡",
            preferredChainIds = listOf("writing", "study"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),

        // --- NPCS (Pedidos Normales -> Monedas principales) ---
        OrderChatTemplate(
            id = "chat_mika_bakery",
            requesterId = "mika",
            isLoveInterest = false,
            requestMessage = "¡Hola Ronnie! Estoy preparando una tarde de repostería y me faltan cositas dulces ✨",
            ronnieReplyMessage = "¡Te envío esto volando, Mika! Seguro los postres quedan deliciosos ♡",
            preferredChainIds = listOf("baking", "skincare"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),
        OrderChatTemplate(
            id = "chat_elliot_books",
            requesterId = "elliot",
            isLoveInterest = false,
            requestMessage = "Necesito organizar la librería del barrio hoy... ¿tienes algo de estudio o escritura?",
            ronnieReplyMessage = "¡Aquí tienes, Elliot! Ánimo con todo el trabajo en la librería ♡",
            preferredChainIds = listOf("study", "writing"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        ),
        OrderChatTemplate(
            id = "chat_clara_flowers",
            requesterId = "clara",
            isLoveInterest = false,
            requestMessage = "¡Hola! Estoy armando unos arreglos florales y detallitos de regalo para el vecindario 🌸",
            ronnieReplyMessage = "¡Ojalá te sirva muchísimo, Clara! Tus arreglos siempre alegran el día ♡",
            preferredChainIds = listOf("art", "fashion", "collectibles"),
            itemCount = 2,
            minTier = 1,
            maxTier = 2
        )
    ) + ExtraNpcsCatalog.extraNpcOrderTemplates

    fun templateById(templateId: String): OrderChatTemplate? =
        templates.firstOrNull { it.id == templateId }

    fun resolveTemplate(order: LoveOrderDoc): OrderChatTemplate {
        val exact = templateById(order.templateId)
        if (exact != null) return exact
        return templates.firstOrNull { it.requesterId == order.requesterId }
            ?: if (order.specialOrder) {
                OrderChatTemplate(
                    id = "fallback_boy",
                    requesterId = order.requesterId,
                    isLoveInterest = true,
                    requestMessage = "¿Podrías ayudarme a conseguir estos objetos especiales? ♡",
                    ronnieReplyMessage = "¡Aquí los tienes! Me alegra mucho ayudarte ♡",
                    preferredChainIds = listOf("music", "gaming")
                )
            } else {
                OrderChatTemplate(
                    id = "fallback_npc",
                    requesterId = order.requesterId,
                    isLoveInterest = false,
                    requestMessage = "¡Hola! ¿Tendrás estos artículos disponibles?",
                    ronnieReplyMessage = "¡Con gusto te los comparto! Qué alegría haber ayudado ♡",
                    preferredChainIds = listOf("baking", "study")
                )
            }
    }

    fun generateOrder(
        isLoveInterest: Boolean,
        cooldownUntilEpochMs: Long = 0L,
        id: String = ""
    ): LoveOrderDoc {
        val pool = templates.filter { it.isLoveInterest == isLoveInterest }
        val chosen = pool.random()
        val chains = chosen.preferredChainIds.ifEmpty { listOf("music", "baking") }

        val keys = List(chosen.itemCount) {
            val cId = chains.random()
            val maxPossible = MergeCatalog.maxTier(cId).coerceAtMost(chosen.maxTier)
            val minPossible = chosen.minTier.coerceIn(1, maxPossible)
            val tier = if (minPossible >= maxPossible) minPossible else Random.nextInt(minPossible, maxPossible + 1)
            "$cId:$tier"
        }

        val tierScore = keys.sumOf { key ->
            key.split(":").getOrNull(1)?.toIntOrNull() ?: 1
        }
        val rewardAmount = if (isLoveInterest) {
            (30L + tierScore * 12L).coerceIn(35L, 140L)
        } else {
            (45L + tierScore * 20L).coerceIn(55L, 220L)
        }
        val affinityReward = if (isLoveInterest) (15L + tierScore * 3L) else 0L

        return LoveOrderDoc(
            id = id,
            requesterId = chosen.requesterId,
            specialOrder = isLoveInterest,
            requiredItemKeys = keys,
            rewardType = if (isLoveInterest) "boy_coin" else "coins",
            rewardAmount = rewardAmount,
            affinityReward = affinityReward,
            completed = false,
            templateId = chosen.id,
            cooldownUntilEpochMs = cooldownUntilEpochMs
        )
    }

    fun starterOrders(): List<LoveOrderDoc> = listOf(
        LoveOrderDoc(
            id = "starter_0",
            requesterId = "jasper",
            specialOrder = true,
            requiredItemKeys = listOf("music:1", "gaming:1"),
            rewardType = "boy_coin",
            rewardAmount = 54L,
            affinityReward = 21L,
            completed = false,
            templateId = "chat_jasper_night",
            cooldownUntilEpochMs = 0L
        ),
        LoveOrderDoc(
            id = "starter_1",
            requesterId = "june",
            specialOrder = true,
            requiredItemKeys = listOf("skincare:1", "baking:1"),
            rewardType = "boy_coin",
            rewardAmount = 54L,
            affinityReward = 21L,
            completed = false,
            templateId = "chat_june_calm",
            cooldownUntilEpochMs = 0L
        ),
        LoveOrderDoc(
            id = "starter_2",
            requesterId = "mika",
            specialOrder = false,
            requiredItemKeys = listOf("baking:1", "skincare:1"),
            rewardType = "coins",
            rewardAmount = 85L,
            affinityReward = 0L,
            completed = false,
            templateId = "chat_mika_bakery",
            cooldownUntilEpochMs = 0L
        ),
        LoveOrderDoc(
            id = "starter_3",
            requesterId = "elliot",
            specialOrder = false,
            requiredItemKeys = listOf("study:1", "writing:1"),
            rewardType = "coins",
            rewardAmount = 85L,
            affinityReward = 0L,
            completed = false,
            templateId = "chat_elliot_books",
            cooldownUntilEpochMs = 0L
        ),
        LoveOrderDoc(
            id = "starter_4",
            requesterId = "clara",
            specialOrder = false,
            requiredItemKeys = listOf("art:1", "fashion:1"),
            rewardType = "coins",
            rewardAmount = 85L,
            affinityReward = 0L,
            completed = false,
            templateId = "chat_clara_flowers",
            cooldownUntilEpochMs = 0L
        )
    )
}
