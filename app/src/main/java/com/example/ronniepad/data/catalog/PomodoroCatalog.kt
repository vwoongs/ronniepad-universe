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
}
