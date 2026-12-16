package com.example.ronniepad.data.catalog

import com.example.ronniepad.model.StoryChoiceDef
import com.example.ronniepad.model.StoryEpisodeDef
import com.example.ronniepad.model.StoryNodeDef

object StoriesCatalog {
    fun episodesFor(companionId: String): List<StoryEpisodeDef> {
        val c = CompanionsCatalog.byId(companionId)
        val name = c.name
        return listOf(
            StoryEpisodeDef(
                id = "${companionId}_prologue",
                title = "Prólogo",
                subtitle = "Primer encuentro en Ronniepad",
                nodes = listOf(
                    StoryNodeDef(
                        id = "n1",
                        speaker = "Ronnie ♡",
                        text = "Las luces cálidas de mi habitación iluminan la tarde. Alguien toca suavemente la puerta...",
                        nextNodeId = "n2"
                    ),
                    StoryNodeDef(
                        id = "n2",
                        speaker = "$name ♡",
                        text = c.roomGreeting,
                        choices = listOf(
                            StoryChoiceDef("c1", "\"Qué alegría verte por aquí, $name.\"", "n3a", affinityDelta = 15),
                            StoryChoiceDef("c2", "\"¿No tenías algo mejor que hacer?\"", "n3b", affinityDelta = 10)
                        )
                    ),
                    StoryNodeDef(
                        id = "n3a",
                        speaker = "$name ♡",
                        text = "...No me mires así de cerca. Me alegra estar contigo, aunque me cueste admitirlo. ♡",
                        useHappyPortrait = true,
                        nextNodeId = null
                    ),
                    StoryNodeDef(
                        id = "n3b",
                        speaker = "$name ♡",
                        text = "Hmph. Contigo nunca hay nada mejor que hacer, Ronnie.",
                        nextNodeId = null
                    )
                )
            ),
            StoryEpisodeDef(
                id = "${companionId}_ep01",
                title = "Episodio 01",
                subtitle = "Pequeños detalles cotidianos",
                nodes = listOf(
                    StoryNodeDef(
                        id = "n1",
                        speaker = "$name ♡",
                        text = "¿Por qué sigues aquí? ¿No tienes cosas que ordenar en tu habitación?",
                        choices = listOf(
                            StoryChoiceDef("c1", "\"Solo quería pasar tiempo contigo.\"", "n2a", affinityDelta = 20),
                            StoryChoiceDef("c2", "\"Estaba preparando un regalo para ti.\"", "n2b", affinityDelta = 15)
                        )
                    ),
                    StoryNodeDef(
                        id = "n2a",
                        speaker = "$name ♡",
                        text = "Eres demasiado honesta... Ven, siéntate a mi lado un momento. ♡",
                        useHappyPortrait = true,
                        nextNodeId = null
                    ),
                    StoryNodeDef(
                        id = "n2b",
                        speaker = "$name ♡",
                        text = "¿Para mí? Acepto cualquier detalle si viene de tus manos. ♡",
                        useHappyPortrait = true,
                        nextNodeId = null
                    )
                )
            ),
            StoryEpisodeDef(
                id = "${companionId}_ep02a",
                title = "Rama A · Distancia",
                subtitle = "Una conversación tranquila (Gratis)",
                nodes = listOf(
                    StoryNodeDef(
                        id = "n1",
                        speaker = "$name ♡",
                        text = "A veces pienso que nos entendemos mejor cuando no forzamos las palabras.",
                        choices = listOf(
                            StoryChoiceDef("c1", "\"Tomémonos nuestro tiempo.\"", "n2", affinityDelta = 15),
                            StoryChoiceDef("c2", "\"Me gusta tu compañía tranquila.\"", "n2", affinityDelta = 20)
                        )
                    ),
                    StoryNodeDef(
                        id = "n2",
                        speaker = "$name ♡",
                        text = "Gracias por respetar mi ritmo, Ronnie. Eso vale muchísimo para mí.",
                        useHappyPortrait = true,
                        nextNodeId = null
                    )
                )
            ),
            StoryEpisodeDef(
                id = "${companionId}_ep02b",
                title = "Rama B · Confianza",
                subtitle = "Descubre su lado más cercano (Moneda de $name)",
                isBranchB = true,
                unlockSpecialCoins = 60,
                nodes = listOf(
                    StoryNodeDef(
                        id = "n1",
                        speaker = "$name ♡",
                        text = "Si te quedas esta noche viendo las luces lavanda, te contaré un secreto que nadie más sabe...",
                        choices = listOf(
                            StoryChoiceDef("c1", "\"Prometo escucharte con todo el corazón.\"", "n2", affinityDelta = 35),
                            StoryChoiceDef("c2", "\"Me quedo contigo todo el tiempo que quieras.\"", "n2", affinityDelta = 40)
                        )
                    ),
                    StoryNodeDef(
                        id = "n2",
                        speaker = "$name ♡",
                        text = "Desde que llegaste a este pequeño espacio, todo se siente como un hogar. ♡",
                        useHappyPortrait = true,
                        nextNodeId = null
                    )
                )
            ),
            StoryEpisodeDef(
                id = "${companionId}_true_route",
                title = "Ruta Verdadera ♡",
                subtitle = "Requiere afinidad nivel 3 • Recompensas exclusivas",
                requiredAffinityLevel = 3,
                isTrueRouteFinale = true,
                nodes = listOf(
                    StoryNodeDef(
                        id = "n1",
                        speaker = "Ronnie ♡",
                        text = "Todo lo que construimos, cada regalo y cada decisión, nos trajo hasta este instante bajo las flores pastel.",
                        nextNodeId = "n2"
                    ),
                    StoryNodeDef(
                        id = "n2",
                        speaker = "$name ♡",
                        text = "No necesito buscar nada más fuera de aquí. Gracias por elegirme y compartir este camino juntos, Ronnie. ♡",
                        useHappyPortrait = true,
                        choices = listOf(
                            StoryChoiceDef("c1", "\"Siempre serás mi persona favorita ♡\"", "n3", affinityDelta = 50)
                        )
                    ),
                    StoryNodeDef(
                        id = "n3",
                        speaker = "$name ♡",
                        text = "Este recuerdo es solo nuestro. Para siempre. ♡",
                        useHappyPortrait = true,
                        nextNodeId = null
                    )
                )
            )
        )
    }
}
