package com.example.ronniepad.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserStateDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Ronnie",
    val username: String = "ronniepad",
    val bioStatus: String = "Soñando en rosa... ♡",
    val pronouns: String = "ella/she",
    val aboutMe: String = "A little space for all the things you love.",
    val hobbies: String = "Leer, escuchar música, jugar ♡",
    val favorites: String = "K-pop, pastel, café, gatos ♡",
    val favoriteCharacterId: String = "jasper",
    val profileThemeId: String = "coquette_pink",
    val activeCompanionId: String = "jasper",
    val equippedOutfitId: String = "outfit_bunny",
    val equippedHairId: String = "hair_wavy_brown",
    val equippedTopId: String = "top_bunny_hoodie",
    val equippedBottomId: String = "bottom_pleated_skirt",
    val equippedShoesId: String = "shoes_mary_janes",
    val equippedAccessoryId: String = "acc_pink_clip",
    val bedFurnitureId: String = "bed_lavender",
    val wallFurnitureId: String = "wall_fairy_lights",
    val plantFurnitureId: String = "plant_tulips",
    val rugFurnitureId: String = "rug_cloud",
    val lampFurnitureId: String = "lamp_star",
    val coins: Long = 2450L,
    val gems: Long = 350L,
    val energy: Long = 45L,
    val maxEnergy: Long = 100L,
    val lastEnergyEpochMs: Long = 0L,
    val playerLevel: Long = 1L,
    val playerXp: Long = 0L,
    val lastDailyGiftDate: String = "",
    val pomodoroSessions: Long = 0L,
    val pomodoroEndEpochMs: Long = 0L,
    val pomodoroMode: String = "study",
    val unlockedOutfits: List<String> = listOf("outfit_bunny", "outfit_coquette"),
    val unlockedFurniture: List<String> = listOf(
        "bed_lavender", "wall_fairy_lights", "plant_tulips", "rug_cloud", "lamp_star"
    ),
    val unlockedCGs: List<String> = emptyList(),
    val unlockedTitles: List<String> = emptyList(),
    val equippedTitle: String = "",
    val redeemedCodes: List<String> = emptyList(),
    val soundEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val showRonnie: Boolean = true,
    val showCompanion: Boolean = true,
    val companionOutfits: List<String> = listOf(
        "jasper:jasper_hoodie",
        "johannes:johannes_cardigan",
        "june:june_coat",
        "jiwan:jiwan_knit",
        "dante:dante_royal",
        "jt:jt_casual"
    ),
    val unlockedStickers: List<String> = listOf(
        "stk_star_pillow",
        "stk_boba",
        "stk_cat",
        "stk_plush_bunny",
        "stk_book",
        "stk_fairy_jar"
    ),
    val placedStickers: List<String> = listOf(
        "p1:stk_star_pillow:0.20:0.78",
        "p2:stk_cat:0.80:0.80"
    ),
    val preferredCurrencyId: String = "coins",
    val volumeLevel: Long = 80L,
    val largeTextEnabled: Boolean = false,
    val highContrastEnabled: Boolean = false,
    val themeShadeMode: String = "medium",
    val themeAccentId: String = "pink",
    val ronnieSkinId: String = "skin_ronnie_classic",
    val profileIconType: String = "skin",
    val profileIconValue: String = "skin_ronnie_classic",
    val profileBannerType: String = "preset",
    val profileBannerValue: String = "banner_jasper",
    val relationshipMode: String = "Enamorada de",
    val relationshipCompanionId: String = "jasper",
    val relationshipCustomText: String = "",
    val blogSubtitle: String = "Mi pequeño rincón digital",
    val aboutTitle: String = "Sobre mí",
    val hobbiesTitle: String = "Mis pasatiempos",
    val favoritesTitle: String = "Mis favoritos",
    val customSectionTitle: String = "Diario del blog",
    val customSectionBody: String = "Decorando mi espacio y coleccionando recuerdos.",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BoardCellDoc(
    @DocumentId val id: String = "",
    val row: Long = 0L,
    val col: Long = 0L,
    val chainId: String = "",
    val tier: Long = 1L,
    val storageSlot: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CompanionProgressDoc(
    @DocumentId val id: String = "",
    val companionId: String = "",
    val affinityPoints: Long = 0L,
    val affinityLevel: Long = 1L,
    val completedEpisodes: List<String> = emptyList(),
    val unlockedBranches: List<String> = emptyList(),
    val savedChoices: List<String> = emptyList(),
    val trueRouteCompleted: Boolean = false,
    val specialCoins: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LoveOrderDoc(
    @DocumentId val id: String = "",
    val requesterId: String = "",
    val specialOrder: Boolean = false,
    val requiredItemKeys: List<String> = emptyList(),
    val rewardType: String = "coins",
    val rewardAmount: Long = 50L,
    val affinityReward: Long = 10L,
    val completed: Boolean = false,
    val templateId: String = "",
    val cooldownUntilEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlayerNoteDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val content: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EconomyTransactionDoc(
    @DocumentId val id: String = "",
    val txType: String = "rewarded_ad",
    val productId: String = "",
    val gemsGranted: Long = 0L,
    val coinsGranted: Long = 0L,
    val energyGranted: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
