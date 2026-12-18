package com.example.ronniepad.data.catalog

import com.example.ronniepad.R
import com.example.ronniepad.data.npcs.ExtraNpcsCatalog
import com.example.ronniepad.model.AffinityDialogueRank
import com.example.ronniepad.model.CompanionInfo
import com.example.ronniepad.model.NpcInfo
import com.example.ronniepad.model.TieredDialogueLine
import com.example.ronniepad.ui.theme.DanteBlue
import com.example.ronniepad.ui.theme.JasperPurple
import com.example.ronniepad.ui.theme.JiwanSilver
import com.example.ronniepad.ui.theme.JohannesBeige
import com.example.ronniepad.ui.theme.JtRed
import com.example.ronniepad.ui.theme.JuneGreen

object CompanionsCatalog {
    val companions: List<CompanionInfo> = listOf(
        CompanionInfo(
            id = "jasper",
            name = "Jasper",
            archetype = "Tsundere • Morado",
            roleSummary = "Programador y coleccionista. Amante de la tecnología, videojuegos y cultura geek.",
            signatureColor = JasperPurple,
            portraitRes = R.drawable.img_char_jasper,
            bannerRes = R.drawable.img_jasper_banner,
            vnPortraitRes = R.drawable.img_jasper_vn,
            happyRes = R.drawable.img_jasper_happy,
            studyRes = R.drawable.img_study_jasper,
            trueCgRes = R.drawable.img_cg_jasper_beloved,
            trueRouteTitle = "Jasper's Beloved ♡",
            roomGreeting = "...Qué bien verte de nuevo. No es que estuviera esperando.",
            interactLines = listOf(
                "No es tan fácil como crees... pero quédate un rato más.",
                "Estaba depurando un código, aunque hablar contigo distrae menos de lo que pensaba.",
                "¿Trajiste algo interesante o solo vienes a molestarme? ♡"
            ),
            tieredDialogues = listOf(
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Estoy ocupado compilando. No toques mi escritorio sin avisar."),
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "¿Necesitas algo o solo pasabas por aquí?"),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Estaba depurando un código, aunque hablar contigo distrae menos de lo que pensaba."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "¿Trajiste algo nuevo para la habitación? Tiene buen estilo."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Si alguien vuelve a darte problemas, avísame primero. Siempre cubro tu espalda."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Dejé un espacio libre en mi estantería solo para tus cosas. ♡"),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "No me importa admitirlo ya... mi día empieza de verdad cuando entras aquí."),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Guardé todas tus partidas favoritas en un servidor privado para los dos. ♡"),
                TieredDialogueLine(AffinityDialogueRank.OBSESIONADO, "No mires el teléfono de nadie más cuando estás conmigo, Ronnie. Todo mi código gira alrededor de ti.")
            ),
            giftReactionLine = "...Gracias. En serio. Lo guardaré en mi estantería especial. ♡",
            favoriteChainId = "gaming",
            seasonTitle = "Temporada 1 · A Complicated Connection",
            currencyName = "Tokens de Jasper",
            currencyEmoji = "🟣"
        ),
        CompanionInfo(
            id = "johannes",
            name = "Johannes",
            archetype = "Yandere Soft Boy • Beige",
            roleSummary = "Primo de Jasper. Otaku, afectuoso y de devoción profunda y dulce.",
            signatureColor = JohannesBeige,
            portraitRes = R.drawable.img_char_johannes,
            bannerRes = R.drawable.img_banner_johannes_1797617933329,
            vnPortraitRes = R.drawable.img_char_johannes,
            happyRes = R.drawable.img_char_johannes,
            studyRes = null,
            trueCgRes = R.drawable.img_cg_jasper_beloved,
            trueRouteTitle = "Johannes' Sweetheart ♡",
            roomGreeting = "Ronnie ♡ Estaba pensando en ti... ¿cómo estuvo tu día?",
            interactLines = listOf(
                "Todo en esta habitación se siente más cálido cuando estás aquí.",
                "Anoté tus cosas favoritas para no olvidar ninguna, ¿te parece bien? ♡",
                "No hace falta que mires a nadie más mientras yo esté contigo."
            ),
            tieredDialogues = listOf(
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Oh, hola... perdón si estoy algo callado leyendo mi manga."),
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Si quieres sentarte ahí está bien, intentaré no estorbar."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Todo en esta habitación se siente más cálido cuando estás aquí."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Anoté tus postres favoritos para la próxima tarde de té. ♡"),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Prometo cuidar de tu sonrisa cada día, pase lo que pase afuera."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Solo dime qué necesitas y lo conseguiré antes de que parpadees. ♡"),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Eres mi mundo entero en este cuarto pastel. Quédate cerquita de mí."),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Cada minuto lejos de ti me parece eterno, Ronnie... ♡"),
                TieredDialogueLine(AffinityDialogueRank.OBSESIONADO, "Nadie va a quererte ni protegerte como yo. Eres solo mía aquí dentro, ¿verdad? ♡")
            ),
            giftReactionLine = "¡Es de tu parte! Nunca voy a separarme de esto, lo prometo. ♡",
            favoriteChainId = "collectibles",
            seasonTitle = "Temporada 1 · Devotion in Pastel",
            currencyName = "Lazos de Johannes",
            currencyEmoji = "🎀"
        ),
        CompanionInfo(
            id = "june",
            name = "June",
            archetype = "Kuudere • Verde",
            roleSummary = "Elegante, tranquilo y protector. Siempre atento a tu bienestar.",
            signatureColor = JuneGreen,
            portraitRes = R.drawable.img_char_june,
            bannerRes = R.drawable.img_banner_june_1797617933891,
            vnPortraitRes = R.drawable.img_char_june,
            happyRes = R.drawable.img_char_june,
            studyRes = null,
            trueCgRes = R.drawable.img_cg_jasper_beloved,
            trueRouteTitle = "June's Muse ♡",
            roomGreeting = "Buenas. Preparé té tibio por si necesitas descansar un momento.",
            interactLines = listOf(
                "Tu ritmo es el correcto. No te apresures por nada.",
                "Si algo te preocupa, puedes dejarlo en mis manos.",
                "El silencio contigo siempre resulta reconfortante."
            ),
            tieredDialogues = listOf(
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Buenas. Mantengamos la calma en la sala."),
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Estoy leyendo. Avísame solo si es urgente."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Tu ritmo es el correcto. No te apresures por nada."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "El silencio contigo siempre resulta reconfortante."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Si algo te preocupa, puedes dejarlo en mis manos sin dudar."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Siempre tendré una taza tibia lista para ti cuando regreses."),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "No suelo expresar mucho con palabras, pero mi corazón te pertenece por completo."),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Mi único deseo es ser el refugio al que siempre vuelvas. ♡"),
                TieredDialogueLine(AffinityDialogueRank.OBSESIONADO, "No permitiré que nadie altere tu paz ni te aparte de mi lado. Quédate bajo mi cuidado para siempre.")
            ),
            giftReactionLine = "Un detalle muy considerado. Gracias por pensar en mí.",
            favoriteChainId = "skincare",
            seasonTitle = "Temporada 1 · Quiet Sanctuary",
            currencyName = "Hojas de June",
            currencyEmoji = "🍵"
        ),
        CompanionInfo(
            id = "jiwan",
            name = "Jiwan",
            archetype = "Dandere • Plateado",
            roleSummary = "Misterioso, reservado, delicado y profundamente afectuoso.",
            signatureColor = JiwanSilver,
            portraitRes = R.drawable.img_char_jiwan,
            bannerRes = R.drawable.img_banner_jiwan_1797617935425,
            vnPortraitRes = R.drawable.img_char_jiwan,
            happyRes = R.drawable.img_char_jiwan,
            studyRes = null,
            trueCgRes = R.drawable.img_cg_jasper_beloved,
            trueRouteTitle = "Jiwan's Darling ♡",
            roomGreeting = "Ah... volviste. Me alegra mucho poder verte hoy.",
            interactLines = listOf(
                "A veces me cuesta encontrar las palabras, pero me encanta escucharte.",
                "Esta habitación brilla más cuando decoras cada rincón a tu gusto.",
                "¿Puedo quedarme aquí en silencio acompañándote?"
            ),
            tieredDialogues = listOf(
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "...Disculpa, suelo pasar desapercibido en un rincón."),
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "No hace falta que hables conmigo si estás ocupada."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "A veces me cuesta encontrar las palabras, pero me encanta escucharte."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Esta habitación brilla más cuando decoras cada rincón a tu gusto."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Aunque sea reservado, seré la primera persona en acudir cuando me llames."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Contigo dejo de tener miedo al silencio. ♡"),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Cada estrella que miro por la ventana me recuerda el brillo de tus ojos."),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Por favor, no sueltes mi mano... eres mi lugar seguro. ♡"),
                TieredDialogueLine(AffinityDialogueRank.OBSESIONADO, "Me volví adicto al sonido de tu voz. Si desapareces un segundo, siento que el mundo se apaga.")
            ),
            giftReactionLine = "...Es precioso. Gracias por acordarte de mí, Ronnie. ♡",
            favoriteChainId = "fashion",
            seasonTitle = "Temporada 1 · Silver Whisper",
            currencyName = "Perlas de Jiwan",
            currencyEmoji = "🌙"
        ),
        CompanionInfo(
            id = "dante",
            name = "Dante",
            archetype = "Oujidere • Azul",
            roleSummary = "Magnético, orgulloso y provocador. Disfruta que Ronnie lo desafíe.",
            signatureColor = DanteBlue,
            portraitRes = R.drawable.img_char_dante,
            bannerRes = R.drawable.img_banner_dante_1797617935594,
            vnPortraitRes = R.drawable.img_char_dante,
            happyRes = R.drawable.img_char_dante,
            studyRes = null,
            trueCgRes = R.drawable.img_cg_jasper_beloved,
            trueRouteTitle = "Dante's Favorite ♡",
            roomGreeting = "Por fin apareces. Creí que te habías rendido tan pronto, princesa.",
            interactLines = listOf(
                "Me gusta cuando respondes con esa chispa. No cambies eso.",
                "Rivalizar con J.T. es aburrido; prefiero tu atención completa.",
                "Admite que extrañabas escuchar mi voz. ♡"
            ),
            tieredDialogues = listOf(
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Te concedo cinco minutos de mi tiempo. Haz que valga la pena."),
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "No todos tienen el privilegio de hablarme tan cerca."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Me gusta cuando respondes con esa chispa. No cambies eso."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Admite que extrañabas escuchar mi voz. ♡"),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Nadie se atreve a tocarte mientras lleves mi respaldo, princesa."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Dejaría cualquier evento importante solo por venir a verte."),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Incluso mi orgullo se rinde por completo frente a una sonrisa tuya. ♡"),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "La única corona que quiero es ser tu favorito absoluto."),
                TieredDialogueLine(AffinityDialogueRank.OBSESIONADO, "Toda tu atención me pertenece por derecho. Olvida a J.T. y a cualquiera que ose mirarte.")
            ),
            giftReactionLine = "Vaya, tienes mejor gusto de lo que esperaba. Nada mal. ♡",
            favoriteChainId = "art",
            seasonTitle = "Temporada 1 · Crown & Challenge",
            currencyName = "Coronas de Dante",
            currencyEmoji = "👑"
        ),
        CompanionInfo(
            id = "jt",
            name = "J.T.",
            archetype = "Deredere • Rojo",
            roleSummary = "Escritor relajado, cálido y hogareño. Un verdadero refugio emocional.",
            signatureColor = JtRed,
            portraitRes = R.drawable.img_char_jt,
            bannerRes = R.drawable.img_banner_jt_1797617935255,
            vnPortraitRes = R.drawable.img_char_jt,
            happyRes = R.drawable.img_char_jt,
            studyRes = null,
            trueCgRes = R.drawable.img_cg_jasper_beloved,
            trueRouteTitle = "J.T.'s Girl ♡",
            roomGreeting = "¡Hey, Ronnie! Justo estaba escribiendo algo que me recordó a ti ♡",
            interactLines = listOf(
                "Si el día estuvo pesado, siéntate conmigo y respira hondo.",
                "Dante siempre quiere competir, pero aquí solo importas tú.",
                "Eres mi parte favorita de cualquier historia que escriba."
            ),
            tieredDialogues = listOf(
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Dame un segundo, estoy buscando una palabra para este borrador."),
                TieredDialogueLine(AffinityDialogueRank.INDIFERENTE, "Ah, hola. Siéntete libre de dar una vuelta por ahí."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Si el día estuvo pesado, siéntate conmigo y respira hondo."),
                TieredDialogueLine(AffinityDialogueRank.NORMAL, "Dante siempre quiere competir, pero aquí solo importas tú."),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Sea cual sea la tormenta, siempre tendrás un hogar cálido a mi lado. ♡"),
                TieredDialogueLine(AffinityDialogueRank.LEAL, "Tú eres mi musa más sincera, Ronnie."),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Cada capítulo nuevo que escribo termina con una dedicatoria escondida para ti. ♡"),
                TieredDialogueLine(AffinityDialogueRank.DEVOTO, "Te amo más de lo que cualquier novela podría explicar."),
                TieredDialogueLine(AffinityDialogueRank.OBSESIONADO, "No puedo escribir una sola página si no estás en mi mente. Quédate aquí donde pueda verte siempre. ♡")
            ),
            giftReactionLine = "¡Me encanta! Ya me inspiraste para el siguiente capítulo ♡",
            favoriteChainId = "writing",
            seasonTitle = "Temporada 1 · Warm Pages",
            currencyName = "Plumas de J.T.",
            currencyEmoji = "✒️"
        )
    )

    val npcs: List<NpcInfo> = listOf(
        NpcInfo(
            id = "mika",
            name = "Mika",
            role = "NPC • Repostería Cozy",
            avatarRes = R.drawable.img_npc_mika,
            bannerRes = R.drawable.img_gift_box,
            signatureColorHex = com.example.ronniepad.ui.theme.CharacterMasterColors.npcBaseColorHex("mika")
        ),
        NpcInfo(
            id = "elliot",
            name = "Elliot",
            role = "NPC • Librería del Barrio",
            avatarRes = R.drawable.img_npc_elliot,
            bannerRes = R.drawable.img_pomodoro_desk,
            signatureColorHex = com.example.ronniepad.ui.theme.CharacterMasterColors.npcBaseColorHex("elliot")
        ),
        NpcInfo(
            id = "clara",
            name = "Clara",
            role = "NPC • Floristería Pastel",
            avatarRes = R.drawable.img_expr_happy, // Reemplaza luego con R.drawable.tu_npc_clara si deseas
            bannerRes = R.drawable.img_my_room_scene,
            signatureColorHex = com.example.ronniepad.ui.theme.CharacterMasterColors.npcBaseColorHex("clara")
        )
    ) + ExtraNpcsCatalog.extraNpcs

    fun byId(id: String): CompanionInfo =
        companions.firstOrNull { it.id == id } ?: companions.first()

    fun npcById(id: String): NpcInfo? = npcs.firstOrNull { it.id == id }

    fun currentDialogueRank(affinityLevel: Long): AffinityDialogueRank = when {
        affinityLevel >= AffinityDialogueRank.OBSESIONADO.minLevel -> AffinityDialogueRank.OBSESIONADO
        affinityLevel >= AffinityDialogueRank.DEVOTO.minLevel -> AffinityDialogueRank.DEVOTO
        affinityLevel >= AffinityDialogueRank.LEAL.minLevel -> AffinityDialogueRank.LEAL
        affinityLevel >= 3L -> AffinityDialogueRank.NORMAL
        else -> AffinityDialogueRank.INDIFERENTE
    }

    /**
     * Devuelve el banco de diálogos activo según el nivel de afinidad:
     * - En Nv. 1-2 incluye "Indiferente" + "Normal".
     * - Desde Nv. 3+ se eliminan por completo los diálogos "Indiferente" para reflejar progreso real,
     *   desbloqueando progresivamente "Leal" (Nv.5+), "Devoto" (Nv.8+) y "Obsesionado" (Nv.12+).
     */
    fun activeDialoguesFor(companionId: String, affinityLevel: Long): List<TieredDialogueLine> {
        val comp = byId(companionId)
        val hideIndifferent = affinityLevel >= 3L
        val pool = comp.tieredDialogues.filter { line ->
            val unlocked = affinityLevel >= line.rank.minLevel
            val allowedByProgress = !(hideIndifferent && line.rank == AffinityDialogueRank.INDIFERENTE)
            unlocked && allowedByProgress
        }
        return if (pool.isNotEmpty()) {
            pool
        } else {
            comp.interactLines.map { TieredDialogueLine(AffinityDialogueRank.NORMAL, it) }
        }
    }

    fun greetingForAffinity(companionId: String, affinityLevel: Long): String {
        val comp = byId(companionId)
        return when {
            affinityLevel >= 12L -> activeDialoguesFor(companionId, affinityLevel)
                .lastOrNull { it.rank == AffinityDialogueRank.OBSESIONADO }?.text ?: comp.roomGreeting
            affinityLevel >= 8L -> activeDialoguesFor(companionId, affinityLevel)
                .lastOrNull { it.rank == AffinityDialogueRank.DEVOTO }?.text ?: comp.roomGreeting
            affinityLevel >= 5L -> activeDialoguesFor(companionId, affinityLevel)
                .lastOrNull { it.rank == AffinityDialogueRank.LEAL }?.text ?: comp.roomGreeting
            affinityLevel >= 3L -> comp.roomGreeting
            else -> activeDialoguesFor(companionId, affinityLevel)
                .firstOrNull { it.rank == AffinityDialogueRank.INDIFERENTE }?.text ?: comp.roomGreeting
        }
    }
}
