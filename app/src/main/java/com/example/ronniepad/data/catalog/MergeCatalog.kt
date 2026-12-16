package com.example.ronniepad.data.catalog

import com.example.ronniepad.model.MergeChainDef
import com.example.ronniepad.model.MergeGeneratorDef
import com.example.ronniepad.model.MergeRarity
import com.example.ronniepad.model.MergeTierDef

object MergeCatalog {
    val generators: List<MergeGeneratorDef> = listOf(
        MergeGeneratorDef(
            id = "gen_treasures",
            title = "Tesoros",
            subtitle = "Treasure & Collectibles Box",
            associatedWith = "Jasper & Johannes",
            chainIds = listOf("music", "gaming", "collectibles"),
            accentHex = 0xFFC084FC
        ),
        MergeGeneratorDef(
            id = "gen_vanity",
            title = "Neceseres",
            subtitle = "Coquette Vanity / Self-Care",
            associatedWith = "June & Jiwan",
            chainIds = listOf("skincare", "baking", "fashion"),
            accentHex = 0xFFF472B6
        ),
        MergeGeneratorDef(
            id = "gen_thoughts",
            title = "Pensamientos",
            subtitle = "Little Thought Cloud",
            associatedWith = "J.T. & Dante",
            chainIds = listOf("writing", "art", "study"),
            accentHex = 0xFF93C5FD
        )
    )

    val chains: List<MergeChainDef> = listOf(
        MergeChainDef(
            id = "music",
            generatorId = "gen_treasures",
            familyName = "Música",
            accentHex = 0xFFC084FC,
            tiers = listOf(
                MergeTierDef(1, "Nota Musical", "🎵", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Vinilo Retro", "💿", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Audífonos Pastel", "🎧", MergeRarity.RARE, 24),
                MergeTierDef(4, "Lightstick Oficial", "✨", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "gaming",
            generatorId = "gen_treasures",
            familyName = "Videojuegos",
            accentHex = 0xFFA78BFA,
            tiers = listOf(
                MergeTierDef(1, "Ficha Arcade", "🪙", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Control Kawaii", "🎮", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Consola Portátil", "🕹️", MergeRarity.RARE, 24),
                MergeTierDef(4, "Edición Coleccionista", "👾", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "collectibles",
            generatorId = "gen_treasures",
            familyName = "Coleccionismo",
            accentHex = 0xFFF9A8D4,
            tiers = listOf(
                MergeTierDef(1, "Estrellita Brillo", "⭐", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Cámara Instantánea", "📷", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Peluche Conejito", "🐰", MergeRarity.RARE, 24),
                MergeTierDef(4, "Caja Tesoro Dorada", "🎁", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "skincare",
            generatorId = "gen_vanity",
            familyName = "Skincare",
            accentHex = 0xFFF472B6,
            tiers = listOf(
                MergeTierDef(1, "Brote Fresco", "🌱", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Poción Corazón", "🧴", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Perfume Coquette", "🫧", MergeRarity.RARE, 24),
                MergeTierDef(4, "Espejo Floral", "🪞", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "baking",
            generatorId = "gen_vanity",
            familyName = "Repostería",
            accentHex = 0xFFFCA5A5,
            tiers = listOf(
                MergeTierDef(1, "Té Tibio", "🍵", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Cupcake Cereza", "🧁", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Batido Pastel", "🧋", MergeRarity.RARE, 24),
                MergeTierDef(4, "Pastel de Fresas", "🎂", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "fashion",
            generatorId = "gen_vanity",
            familyName = "Moda Coquette",
            accentHex = 0xFFFBCFE8,
            tiers = listOf(
                MergeTierDef(1, "Lazo Rosa", "🎀", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Rosa Encantada", "🌹", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Bolso Pastel", "👜", MergeRarity.RARE, 24),
                MergeTierDef(4, "Corona Princesa", "👑", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "writing",
            generatorId = "gen_thoughts",
            familyName = "Escritura",
            accentHex = 0xFF93C5FD,
            tiers = listOf(
                MergeTierDef(1, "Carta de Amor", "💌", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Diario Lunar", "📘", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Pluma Estilográfica", "✒️", MergeRarity.RARE, 24),
                MergeTierDef(4, "Novela Dedicada", "📖", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "art",
            generatorId = "gen_thoughts",
            familyName = "Arte",
            accentHex = 0xFF67E8F9,
            tiers = listOf(
                MergeTierDef(1, "Flor de Papel", "🌸", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Paleta Acuarela", "🎨", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Maceta Colgante", "🪴", MergeRarity.RARE, 24),
                MergeTierDef(4, "Varita Estelar", "🪄", MergeRarity.SPECIAL, 55)
            )
        ),
        MergeChainDef(
            id = "study",
            generatorId = "gen_thoughts",
            familyName = "Estudios",
            accentHex = 0xFFA5B4FC,
            tiers = listOf(
                MergeTierDef(1, "Nota Adhesiva", "📝", MergeRarity.COMMON, 4),
                MergeTierDef(2, "Leche de Fresa", "🥛", MergeRarity.UNCOMMON, 10),
                MergeTierDef(3, "Mochila Cozy", "🎒", MergeRarity.RARE, 24),
                MergeTierDef(4, "Telescopio Estelar", "🔭", MergeRarity.SPECIAL, 55)
            )
        )
    )

    fun chainById(id: String): MergeChainDef? = chains.firstOrNull { it.id == id }
    fun tierDef(chainId: String, tier: Int): MergeTierDef? =
        chainById(chainId)?.tiers?.firstOrNull { it.tier == tier }
    fun maxTier(chainId: String): Int = chainById(chainId)?.tiers?.maxOfOrNull { it.tier } ?: 4
    fun generatorById(id: String): MergeGeneratorDef =
        generators.firstOrNull { it.id == id } ?: generators.first()
}
