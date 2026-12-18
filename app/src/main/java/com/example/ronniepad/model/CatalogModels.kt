package com.example.ronniepad.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class AffinityDialogueRank(val label: String, val minLevel: Int) {
    INDIFERENTE("Indiferente", 1),
    NORMAL("Normal", 1),
    LEAL("Leal", 5),
    DEVOTO("Devoto", 8),
    OBSESIONADO("Obsesionado", 12)
}

data class TieredDialogueLine(
    val rank: AffinityDialogueRank,
    val text: String
)

data class CompanionInfo(
    val id: String,
    val name: String,
    val archetype: String,
    val roleSummary: String,
    val signatureColor: Color,
    @DrawableRes val portraitRes: Int,
    @DrawableRes val bannerRes: Int?,
    @DrawableRes val vnPortraitRes: Int,
    @DrawableRes val happyRes: Int,
    @DrawableRes val studyRes: Int?,
    @DrawableRes val trueCgRes: Int?,
    val trueRouteTitle: String,
    val roomGreeting: String,
    val interactLines: List<String>,
    val tieredDialogues: List<TieredDialogueLine> = emptyList(),
    val giftReactionLine: String,
    val favoriteChainId: String,
    val seasonTitle: String,
    val currencyName: String,
    val currencyEmoji: String
)

data class NpcInfo(
    val id: String,
    val name: String,
    val role: String,
    @DrawableRes val avatarRes: Int,
    @DrawableRes val vnSpriteRes: Int? = null,
    @DrawableRes val bannerRes: Int? = null,
    val signatureColorHex: Long = 0xFFC06C9BL,
    val bio: String = ""
)

data class RonnieSkinDef(
    val id: String,
    val name: String,
    val styleTag: String,
    @DrawableRes val portraitRes: Int,
    @DrawableRes val avatarRes: Int,
    val baseAccentHex: Long
)

data class ProfileBannerPreset(
    val id: String,
    val name: String,
    @DrawableRes val bannerRes: Int
)

enum class GarmentSlot(val label: String) {
    HAIR("Cabello"),
    TOP("Superior"),
    BOTTOM("Inferior"),
    SHOES("Zapatos"),
    ACCESSORY("Accesorios")
}

data class GarmentItem(
    val id: String,
    val name: String,
    val slot: GarmentSlot,
    val colorHex: Long,
    val unlockPriceCoins: Int = 0,
    @DrawableRes val spriteRes: Int? = null // Reemplaza null con R.drawable.tu_archivo para usar tu propio PNG
)

data class OutfitBundle(
    val id: String,
    val name: String,
    val description: String,
    val hairId: String,
    val topId: String,
    val bottomId: String,
    val shoesId: String,
    val accessoryId: String,
    val priceCoins: Int = 0,
    val isExclusiveTrueRoute: Boolean = false,
    @DrawableRes val spriteRes: Int? = null // Reemplaza null con R.drawable.tu_archivo para sprite completo
)

data class CompanionOutfitDef(
    val id: String,
    val companionId: String,
    val name: String,
    val styleLabel: String,
    val primaryHex: Long,
    val accentHex: Long,
    val badgeEmoji: String,
    @DrawableRes val spriteRes: Int? = null // Reemplaza null con R.drawable.tu_archivo para usar tu PNG del chico
)

enum class FurnitureSlot(val label: String) {
    BED("Cama"),
    WALL("Pared"),
    PLANT("Planta"),
    RUG("Alfombra"),
    LAMP("Lámpara")
}

data class FurnitureItem(
    val id: String,
    val name: String,
    val slot: FurnitureSlot,
    val description: String,
    val priceCoins: Int = 0,
    val isExclusiveTrueRoute: Boolean = false,
    val primaryHex: Long = 0xFFE9D5FF,
    val accentHex: Long = 0xFFC084FC,
    @DrawableRes val spriteRes: Int? = null // Reemplaza null con R.drawable.tu_archivo para usar tu mueble PNG
)

data class RoomStickerDef(
    val id: String,
    val name: String,
    val emoji: String,
    val category: String,
    val bgHex: Long,
    val priceCoins: Int = 0,
    @DrawableRes val spriteRes: Int? = null // Reemplaza null con R.drawable.tu_archivo para sticker PNG personalizado
)

data class PlacedSticker(
    val placementId: String,
    val stickerId: String,
    val xRatio: Float,
    val yRatio: Float
)

enum class MergeRarity(val label: String, val weight: Int) {
    COMMON("Common", 55),
    UNCOMMON("Uncommon", 27),
    RARE("Rare", 14),
    SPECIAL("Special", 4)
}

data class MergeGeneratorDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val associatedWith: String,
    val chainIds: List<String>,
    val accentHex: Long,
    @DrawableRes val spriteRes: Int? = null
)

data class MergeTierDef(
    val tier: Int,
    val name: String,
    val emoji: String,
    val rarity: MergeRarity,
    val sellCoins: Int,
    @DrawableRes val spriteRes: Int? = null
)

data class MergeChainDef(
    val id: String,
    val generatorId: String,
    val familyName: String,
    val accentHex: Long,
    val tiers: List<MergeTierDef>
)

data class StoryChoiceDef(
    val id: String,
    val label: String,
    val nextNodeId: String,
    val affinityDelta: Int = 0
)

data class StoryNodeDef(
    val id: String,
    val speaker: String,
    val text: String,
    val useHappyPortrait: Boolean = false,
    val choices: List<StoryChoiceDef> = emptyList(),
    val nextNodeId: String? = null,
    val frameType: String = "dialogue", // "dialogue" (con nombre), "narration" (solo texto sin nombre), "choice" (decisiones)
    val speakerAvatarType: String = "auto", // "auto", "boy", "ronnie", "npc", "none"
    val characterId: String = "", // ID de chico, skin de Ronnie o NPC extra
    val outfitId: String = "", // ID de ropa/outfit (CustomizationCatalog.outfits / companionOutfits)
    val expressionId: String = "neutral" // "neutral", "happy", "shy", "surprised"
)

data class StoryEpisodeDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val isBranchB: Boolean = false,
    val unlockSpecialCoins: Int = 0,
    val requiredAffinityLevel: Int = 1,
    val isTrueRouteFinale: Boolean = false,
    val nodes: List<StoryNodeDef>
)

data class ShopPackDef(
    val productId: String,
    val title: String,
    val subtitle: String,
    val fallbackPriceLabel: String,
    val gemsAmount: Long,
    val coinsAmount: Long,
    val energyAmount: Long
)

data class InGameShopItem(
    val id: String,
    val targetId: String,
    val category: String,
    val name: String,
    val description: String,
    val priceCoins: Int,
    val currencyCompanionId: String? = null
)
