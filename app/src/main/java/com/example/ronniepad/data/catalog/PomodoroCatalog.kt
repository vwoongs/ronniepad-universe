package com.example.ronniepad.data.catalog

import androidx.annotation.DrawableRes
import com.example.ronniepad.R

data class PomodoroBackgroundDef(
    val id: String,
    val title: String,
    @DrawableRes val bgRes: Int,
    val accentHex: Long
)

data class PomodoroActivityDef(
    val id: String, // "study", "exercise", "work"
    val label: String,
    val shortHint: String
)

data class PomodoroVnChoice(
    val label: String,
    val replyLine: String
)

data class PomodoroVnEncounter(
    val prompt: String,
    val choices: List<PomodoroVnChoice>
)

/**
 * Catálogo modular de Pomodoro Full-Screen.
 *
 * CÓMO AÑADIR FONDOS, GIFs O MÁS DIÁLOGOS EN EL FUTURO:
 * 1. Coloca tus PNG o GIF en app/src/main/res/drawable/ (solo minúsculas y guión bajo).
 *    - Para fondos nuevos: añade un PomodoroBackgroundDef a `backgrounds`.
 *    - Para GIF animado de personaje en Pomodoro: reemplaza o agrega su recurso en
 *      `pomodoroSpriteResFor(characterId, skinId)` (Android 9+ reproduce .gif automáticamente).
 * 2. Para sumar más diálogos por chico o por Ronnie y actividad ("study", "exercise", "work"),
 *    solo agrega nuevas líneas de texto dentro de `dialogueBank`.
 */
object PomodoroCatalog {
    val activities: List<PomodoroActivityDef> = listOf(
        PomodoroActivityDef("study", "Estudio", "Concentración y apuntes"),
        PomodoroActivityDef("exercise", "Ejercicio", "Rutina, cardio o estiramientos"),
        PomodoroActivityDef("work", "Trabajo", "Proyectos y tareas clave")
    )

    val backgrounds: List<PomodoroBackgroundDef> = listOf(
        PomodoroBackgroundDef("bg_room", "Mi Habitación", R.drawable.img_my_room_scene, 0xFFF472B6),
        PomodoroBackgroundDef("bg_desk", "Escritorio Cozy", R.drawable.img_pomodoro_desk, 0xFFA855F7),
        PomodoroBackgroundDef("bg_study", "Estudio Nocturno", R.drawable.img_study_jasper, 0xFF818CF8),
        PomodoroBackgroundDef("bg_terrace", "Atardecer Lavanda", R.drawable.img_jasper_banner, 0xFFC084FC),
        PomodoroBackgroundDef("bg_garden", "Recuerdo Pastel", R.drawable.img_cg_jasper_beloved, 0xFFFB7185)
    )

    fun backgroundById(id: String): PomodoroBackgroundDef =
        backgrounds.firstOrNull { it.id == id } ?: backgrounds.first()

    @DrawableRes
    fun spriteResFor(characterId: String, ronnieSkinId: String): Int {
        return if (characterId == "ronnie") {
            CustomizationCatalog.ronnieSkinById(ronnieSkinId).portraitRes
        } else {
            val comp = CompanionsCatalog.byId(characterId)
            comp.studyRes ?: comp.vnPortraitRes
        }
    }

    // Plantilla extensible de diálogos al tocar al personaje en Pomodoro
    // Clave: "<characterId>:<activityId>"
    private val dialogueBank: Map<String, List<String>> = mapOf(
        "ronnie:study" to listOf(
            "¡Un bloque más y nos merecemos un té boba! ♡",
            "Respira hondo, subraya lo importante y confía en ti.",
            "Me encanta estudiar juntas en silencio bonito."
        ),
        "ronnie:exercise" to listOf(
            "¡Vamos! Cada minuto cuenta para sentirnos con energía ✨",
            "Recuerda hidratarte y cuidar tu postura ♡",
            "¡Tú puedes! Hagamos que el cuerpo se sienta increíble."
        ),
        "ronnie:work" to listOf(
            "Paso a paso terminaremos esa lista de pendientes.",
            "¡Enfoque total! Después te espera tiempo libre ♡",
            "Qué orgullo ver cuánto avanzas hoy."
        ),
        "jasper:study" to listOf(
            "...No me distraigas ahora, pero vas bastante bien.",
            "Si te atoras en algo difícil, dímelo en el descanso.",
            "Me quedaré aquí programando hasta que termines tu bloque. ♡"
        ),
        "jasper:exercise" to listOf(
            "¿Haciendo ejercicio? No te esfuerces de más... toma agua.",
            "Mantén el ritmo. Estaré contando el tiempo por ti.",
            "Te ves genial cuando te propones una meta. ♡"
        ),
        "jasper:work" to listOf(
            "Concentrémonos 25 minutos y luego revisamos los avances.",
            "Silencié tus notificaciones para que nada te estorbe.",
            "Confío en lo capaz que eres. Sigue así. ♡"
        ),
        "johannes:study" to listOf(
            "Preparé un marcador pastel para tus apuntes, Ronnie ♡",
            "Te miro estudiar y todo parece tan tranquilo...",
            "En la pausa te preparo algo dulce, ¿sí?"
        ),
        "johannes:exercise" to listOf(
            "¡Ánimo, Ronnie! Qué bonito verte cuidar de ti ♡",
            "No te separes mucho, quiero animarte de cerca.",
            "¡Un último esfuerzo y te doy un abrazo de descanso!"
        ),
        "johannes:work" to listOf(
            "Aquí estoy a tu lado para cualquier cosa que necesites ♡",
            "Eres la persona más dedicada que conozco.",
            "Cuando termine el reloj, todo ese trabajo habrá valido la pena."
        ),
        "june:study" to listOf(
            "El té sigue tibio. Avanza sin prisa, pero sin pausa.",
            "Organizar las ideas al inicio ahorra la mitad del camino.",
            "Tu calma hace que este lugar se sienta en paz."
        ),
        "june:exercise" to listOf(
            "Controla tu respiración en cada repetición.",
            "El descanso es tan importante como el movimiento mismo.",
            "Bien hecho. Mantén ese equilibrio."
        ),
        "june:work" to listOf(
            "Una tarea a la vez. Yo cuido el tiempo por ti.",
            "Si necesitas despejar la mente, mira por la ventana cinco segundos.",
            "Admiro tu constancia silenciosa."
        ),
        "jiwan:study" to listOf(
            "Shh... estoy leyendo aquí contigo para hacerte compañía. ♡",
            "Lo estás haciendo muy bien... sigue un poquito más.",
            "Cuando suene la campana descansaremos bajo las estrellas."
        ),
        "jiwan:exercise" to listOf(
            "Me da un poco de pena mirar, pero... ¡tú puedes, Ronnie! ♡",
            "Recuerda estirar suave al terminar el bloque.",
            "Tu energía ilumina toda la habitación."
        ),
        "jiwan:work" to listOf(
            "Estaré en silencio para no interrumpir tu inspiración.",
            "Cada pequeño detalle que haces queda precioso.",
            "Qué bonito compartir la tarde trabajando juntos."
        ),
        "dante:study" to listOf(
            "¿Estudiando conmigo? Naturalmente subirás tus notas, princesa.",
            "Demuéstrame de qué estás hecha antes de que acabe el reloj.",
            "Nada mal esa concentración. Sigue impresionándome. ♡"
        ),
        "dante:exercise" to listOf(
            "Ese ritmo es digno de admirar. ¡No te rindas ahora!",
            "Apuesto a que superas tu marca anterior hoy.",
            "Luego celebramos tu esfuerzo como se debe. ♡"
        ),
        "dante:work" to listOf(
            "El éxito combina disciplina y estilo. Tú tienes ambos.",
            "Resuelve ese pendiente y nadie podrá alcanzarte.",
            "Estoy justo aquí vigilando que no olvides descansar."
        ),
        "jt:study" to listOf(
            "¡Tú y yo contra estos apuntes, Ronnie! ♡",
            "Voy anotando ideas mientras tú estudias; hacemos gran equipo.",
            "Cuando acabe la sesión te cuento el capítulo que escribí."
        ),
        "jt:exercise" to listOf(
            "¡Esa es la actitud! Música arriba y energía al cien ♡",
            "¡Vamos! Ya casi llegamos a la pausa.",
            "Nada supera la sensación después de entrenar."
        ),
        "jt:work" to listOf(
            "Vamos paso a paso, sin agobios. ¡Estoy contigo! ♡",
            "Tu esfuerzo siempre inspira mis mejores historias.",
            "Un bloque más de enfoque y celebramos con café."
        )
    )

    fun dialoguesFor(
        characterId: String,
        activityId: String,
        affinityLevel: Long = 1L
    ): List<String> {
        val baseActivityLines = dialogueBank["$characterId:$activityId"]
            ?: dialogueBank["$characterId:study"]
            ?: listOf("¡Hagamos que este tiempo valga la pena juntos! ♡")

        if (characterId == "ronnie") return baseActivityLines

        val tieredLines = CompanionsCatalog.activeDialoguesFor(characterId, affinityLevel)
            .filter {
                // Cuando alcanza nivel 3+, también retiramos tonos fríos/indiferentes en Pomodoro
                it.rank != com.example.ronniepad.model.AffinityDialogueRank.NORMAL
            }
            .map { "[${it.rank.label}] ${it.text}" }

        return if (affinityLevel < 3L) {
            tieredLines + baseActivityLines.drop(1)
        } else {
            baseActivityLines + tieredLines
        }
    }

    private val thoughtBank: Map<String, List<String>> = mapOf(
        "ronnie" to listOf(
            "Qué bonito se siente avanzar poquito a poco hoy...",
            "Ojalá recuerde tomar agüita apenas termine este bloque ✨",
            "Este silencio acogedor hace que todo fluya mejor ♡",
            "Después de esto merecemos algo dulce y calentito..."
        ),
        "jasper" to listOf(
            "Se concentra tanto que ni nota cómo se le frunce el ceño... lindo.",
            "Debería prepararle un café antes de que termine el reloj.",
            "Solo con tenerla cerca hasta este proyecto pesado se siente ligero.",
            "Espero que no esté forzando la vista con la pantalla..."
        ),
        "johannes" to listOf(
            "Su dedicación me derrite el corazón... quiero abrazarla en la pausa.",
            "Qué paz estar aquí viendo cómo cumple sus metas ♡",
            "Anotaré qué postre le gusta más para sorprenderla luego.",
            "¿Estará cómoda? Podría traerle una mantita suave..."
        ),
        "june" to listOf(
            "El ritmo de su respiración suena tranquilo hoy.",
            "Mientras mantenga la calma, todo saldrá exactamente como espera.",
            "El té de matcha ya está en el punto perfecto para el descanso.",
            "Qué admirable constancia tiene cuando se lo propone."
        ),
        "jiwan" to listOf(
            "Cada minuto que pasa cerca de mí hace que mi corazón lata rápido...",
            "Ojalá le guste el bosquejo que estoy haciendo mientras trabaja ♡",
            "No quiero interrumpirla, pero se ve preciosa tan enfocada...",
            "Cuando suene el reloj le preguntaré cómo se siente."
        ),
        "dante" to listOf(
            "Esa disciplina suya siempre termina impresionándome más de lo que admito.",
            "Cuando acabe este bloque, nos escapamos por algo elegante.",
            "Nadie en el mundo se ve tan bien esforzándose como ella ♡",
            "Un minuto más... quiero ver esa sonrisa suya al terminar."
        ),
        "jt" to listOf(
            "Esta escena daría para el capítulo más lindo de mi novela ♡",
            "¡Qué energía tan bonita se respira en esta habitación!",
            "Apenas pare el reloj le cuento la idea que se me acaba de ocurrir.",
            "Paso a paso... sé que hoy va a lograr algo increíble."
        )
    )

    fun thoughtsFor(characterId: String, activityId: String): List<String> {
        val base = thoughtBank[characterId] ?: thoughtBank.getValue("ronnie")
        val actExtra = when (activityId) {
            "exercise" -> "Manteniendo buen ritmo... ¡solo un poco más de energía!"
            "work" -> "Paso a paso se cierra cada pendiente de hoy..."
            else -> "Cada página estudiada suma muchísimo..."
        }
        return base + actExtra
    }

    fun vnEncountersFor(characterId: String, activityId: String): List<PomodoroVnEncounter> {
        val actLabel = when (activityId) {
            "exercise" -> "esta rutina"
            "work" -> "este proyecto"
            else -> "estos apuntes"
        }
        return when (characterId) {
            "jasper" -> listOf(
                PomodoroVnEncounter(
                    prompt = "¿Necesitas un respiro con $actLabel o seguimos a tope?",
                    choices = listOf(
                        PomodoroVnChoice("Seguimos juntos ♡", "Así me gusta. Yo cuido el reloj, tú concéntrate."),
                        PomodoroVnChoice("Dame ánimos primero", "Lo estás haciendo increíble... en serio. Ahora vuelve al ritmo. ♡")
                    )
                ),
                PomodoroVnEncounter(
                    prompt = "Te preparé té tibio al lado. ¿Lo tomas ahora o al terminar?",
                    choices = listOf(
                        PomodoroVnChoice("Un sorbito rápido", "Toma despacio. No quiero que te agotes."),
                        PomodoroVnChoice("Al acabar el bloque", "Hecho. Así tendrá sabor a recompensa ♡")
                    )
                )
            )
            "johannes" -> listOf(
                PomodoroVnEncounter(
                    prompt = "Ronnie, te ves tan concentrada en $actLabel... ¿te acompaño en silencio o te animo?",
                    choices = listOf(
                        PomodoroVnChoice("Quédate cerquita ♡", "No me moveré de tu lado ni un segundo ✨"),
                        PomodoroVnChoice("¡Dime algo dulce!", "Eres mi persona favorita en todo el universo, ¿lo sabías? ♡")
                    )
                )
            )
            "june" -> listOf(
                PomodoroVnEncounter(
                    prompt = "¿Cómo sientes tu mente durante $actLabel?",
                    choices = listOf(
                        PomodoroVnChoice("Enfocado y sereno", "Excelente. Esa claridad vale oro."),
                        PomodoroVnChoice("Un poco cansada", "Respira cuatro segundos y suelta los hombros. Ya falta menos.")
                    )
                )
            )
            "jiwan" -> listOf(
                PomodoroVnEncounter(
                    prompt = "E-em... ¿puedo sentarme un poquito más cerca mientras haces $actLabel?",
                    choices = listOf(
                        PomodoroVnChoice("Claro, ven aquí ♡", "¡Gracias! Prometo no hacer ruido... ♡"),
                        PomodoroVnChoice("Enséñame qué dibujas", "Es... es un retrato tuyo concentrada. ¡No te rías!")
                    )
                )
            )
            "dante" -> listOf(
                PomodoroVnEncounter(
                    prompt = "¿Qué premio prefieres cuando terminemos $actLabel, princesa?",
                    choices = listOf(
                        PomodoroVnChoice("Un café elegante contigo", "Reserva mental confirmada. Gánate ese brindis ♡"),
                        PomodoroVnChoice("Un elogio tuyo", "Ya me tienes completamente admirado hoy. Sigue así.")
                    )
                )
            )
            "jt" -> listOf(
                PomodoroVnEncounter(
                    prompt = "¡Oye! ¿Hacemos una apuesta amistosa con $actLabel?",
                    choices = listOf(
                        PomodoroVnChoice("¡Acepto el reto!", "¡Eso! Quien termine primero invita las galletas ✨"),
                        PomodoroVnChoice("Mejor equipo cooperativo", "¡Equipo invencible entonces! Tú y yo contra el reloj ♡")
                    )
                )
            )
            else -> listOf(
                PomodoroVnEncounter(
                    prompt = "¿Cómo va la energía en $actLabel?",
                    choices = listOf(
                        PomodoroVnChoice("¡A tope, seguimos!", "¡Esa es nuestra magia! Un bloque más ✨"),
                        PomodoroVnChoice("Respiro 5 segs y sigo", "Bien pensado. Cuidar tu ritmo es lo primero ♡")
                    )
                )
            )
        }
    }
}
