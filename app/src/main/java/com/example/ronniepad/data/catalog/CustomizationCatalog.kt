package com.example.ronniepad.data.catalog

import com.example.ronniepad.R
import com.example.ronniepad.model.CompanionOutfitDef
import com.example.ronniepad.model.FurnitureItem
import com.example.ronniepad.model.FurnitureSlot
import com.example.ronniepad.model.GarmentItem
import com.example.ronniepad.model.GarmentSlot
import com.example.ronniepad.model.OutfitBundle
import com.example.ronniepad.model.PlacedSticker
import com.example.ronniepad.model.ProfileBannerPreset
import com.example.ronniepad.model.RonnieSkinDef
import com.example.ronniepad.model.RoomStickerDef

/**
 * Armario Virtual & Placeholders de Ronniepad.
 * Para usar tus propios archivos PNG luego: colócalos en app/src/main/res/drawable/
 * y pasa `spriteRes = R.drawable.nombre_archivo` o agrega nuevas entradas a estas listas.
 */
object CustomizationCatalog {
    // 3 Skins base seleccionables de Ronnie (definen su sprite y avatar en toda la app)
    val ronnieSkins: List<RonnieSkinDef> = listOf(
        RonnieSkinDef(
            id = "skin_ronnie_classic",
            name = "Ronnie Clásica",
            styleTag = "Dulce & Pastel",
            portraitRes = R.drawable.img_ronnie_portrait,
            avatarRes = R.drawable.img_ronnie_avatar,
            baseAccentHex = 0xFFF472B6
        ),
        RonnieSkinDef(
            id = "skin_ronnie_lavender",
            name = "Ronnie Radiante",
            styleTag = "Brillo Lavanda",
            portraitRes = R.drawable.img_expr_happy,
            avatarRes = R.drawable.img_expr_happy,
            baseAccentHex = 0xFFA855F7
        ),
        RonnieSkinDef(
            id = "skin_ronnie_coquette",
            name = "Ronnie Coquette",
            styleTag = "Rubor Suave",
            portraitRes = R.drawable.img_expr_shy,
            avatarRes = R.drawable.img_expr_shy,
            baseAccentHex = 0xFFFB7185
        )
    )

    val profileBannerPresets: List<ProfileBannerPreset> = listOf(
        ProfileBannerPreset("banner_jasper", "Atardecer Lavanda", R.drawable.img_jasper_banner),
        ProfileBannerPreset("banner_room", "Mi Habitación", R.drawable.img_my_room_scene),
        ProfileBannerPreset("banner_study", "Escritorio Cozy", R.drawable.img_pomodoro_desk),
        ProfileBannerPreset("banner_gift", "Caja de Sueños", R.drawable.img_gift_box)
    )

    val garments: List<GarmentItem> = listOf(
        // Peinados (Hair)
        GarmentItem("hair_wavy_brown", "Ondas Chocolate", GarmentSlot.HAIR, 0xFF7B4F3E),
        GarmentItem("hair_lavender_hime", "Lavanda Pastel", GarmentSlot.HAIR, 0xFFC7A8F5),
        GarmentItem("hair_strawberry_bun", "Moñitos Fresa", GarmentSlot.HAIR, 0xFFF3A6C8),
        GarmentItem("hair_silver_bob", "Melena Plata", GarmentSlot.HAIR, 0xFFCBD5E1),

        // Parte Superior (Top)
        GarmentItem("top_bunny_hoodie", "Suéter Conejito Rosa", GarmentSlot.TOP, 0xFFF9A8D4),
        GarmentItem("top_coquette_blouse", "Blusa Coquette Encaje", GarmentSlot.TOP, 0xFFFCE7F3),
        GarmentItem("top_lavender_cardigan", "Cárdigan Lavanda", GarmentSlot.TOP, 0xFFD8B4FE),
        GarmentItem("top_midnight_knit", "Suéter Noche Estrellada", GarmentSlot.TOP, 0xFF818CF8),

        // Parte Inferior (Bottom)
        GarmentItem("bottom_pleated_skirt", "Falda Plisada Blanca", GarmentSlot.BOTTOM, 0xFFFDF2F8),
        GarmentItem("bottom_velvet_skirt", "Falda Terciopelo Ciruela", GarmentSlot.BOTTOM, 0xFF936582),
        GarmentItem("bottom_denim_cozy", "Short Denim Pastel", GarmentSlot.BOTTOM, 0xFF93C5FD),

        // Zapatos (Shoes)
        GarmentItem("shoes_mary_janes", "Mary Janes Charol", GarmentSlot.SHOES, 0xFF684D60),
        GarmentItem("shoes_ribbon_sneakers", "Tenis con Lazos", GarmentSlot.SHOES, 0xFFF9A8D4),

        // Accesorios de cabello/ropa (Accessory)
        GarmentItem("acc_pink_clip", "Broche Lacito Rosa", GarmentSlot.ACCESSORY, 0xFFF472B6),
        GarmentItem("acc_carrot_clip", "Horquilla Zanahoria", GarmentSlot.ACCESSORY, 0xFFFB923C),
        GarmentItem("acc_star_beret", "Boina Estrellitas", GarmentSlot.ACCESSORY, 0xFFA78BFA),
        GarmentItem("acc_none", "Sin accesorio", GarmentSlot.ACCESSORY, 0xFFE5E7EB)
    )

    val outfits: List<OutfitBundle> = listOf(
        OutfitBundle(
            id = "outfit_bunny",
            name = "Bunny Pastel ♡",
            description = "Suéter suave de conejito y falda plisada.",
            hairId = "hair_wavy_brown",
            topId = "top_bunny_hoodie",
            bottomId = "bottom_pleated_skirt",
            shoesId = "shoes_mary_janes",
            accessoryId = "acc_pink_clip",
            priceCoins = 0
        ),
        OutfitBundle(
            id = "outfit_coquette",
            name = "Coquette Dream",
            description = "Blusa delicada con falda ciruela y lazos.",
            hairId = "hair_wavy_brown",
            topId = "top_coquette_blouse",
            bottomId = "bottom_velvet_skirt",
            shoesId = "shoes_ribbon_sneakers",
            accessoryId = "acc_pink_clip",
            priceCoins = 0
        ),
        OutfitBundle(
            id = "outfit_lavender_study",
            name = "Tarde Lavanda",
            description = "Cárdigan cómodo ideal para estudiar o leer.",
            hairId = "hair_lavender_hime",
            topId = "top_lavender_cardigan",
            bottomId = "bottom_pleated_skirt",
            shoesId = "shoes_ribbon_sneakers",
            accessoryId = "acc_carrot_clip",
            priceCoins = 320
        ),
        OutfitBundle(
            id = "outfit_couple_jasper",
            name = "Conjunto Jasper ♡",
            description = "Vestuario exclusivo de pareja al completar la Ruta Verdadera de Jasper.",
            hairId = "hair_lavender_hime",
            topId = "top_midnight_knit",
            bottomId = "bottom_velvet_skirt",
            shoesId = "shoes_mary_janes",
            accessoryId = "acc_star_beret",
            isExclusiveTrueRoute = true
        )
    )

    // Vestuario editable individual por cada chico (prendas exclusivas de cada personaje)
    val companionOutfits: List<CompanionOutfitDef> = listOf(
        // Jasper
        CompanionOutfitDef("jasper_hoodie", "jasper", "Hoodie Nocturno", "Urbano Geek", 0xFF4C3B69, 0xFFA78BFA, "🎧"),
        CompanionOutfitDef("jasper_retro", "jasper", "Chaqueta Arcade", "Gamer Retro", 0xFF312E81, 0xFFC084FC, "🕹️"),
        CompanionOutfitDef("jasper_date", "jasper", "Suéter Morado", "Cita de Noche", 0xFF6B21A8, 0xFFE9D5FF, "💜"),
        // Johannes
        CompanionOutfitDef("johannes_cardigan", "johannes", "Cárdigan Tibio", "Suave Beige", 0xFFD6B48F, 0xFFFFEDD5, "🧸"),
        CompanionOutfitDef("johannes_tea", "johannes", "Suéter Dulce", "Tarde de Té", 0xFFB88663, 0xFFFDE68A, "🎀"),
        CompanionOutfitDef("johannes_cozy", "johannes", "Abrigo Pastel", "Devoto Cozy", 0xFF8C6B53, 0xFFFBCFE8, "🥐"),
        // June
        CompanionOutfitDef("june_coat", "june", "Abrigo Elegante", "Clásico Sereno", 0xFF3F6B58, 0xFF86EFAC, "🍵"),
        CompanionOutfitDef("june_lounge", "june", "Camisa Lino", "Calma Verde", 0xFF2D5A47, 0xFFA7F3D0, "🌿"),
        CompanionOutfitDef("june_night", "june", "Trench Esmeralda", "Paseo Nocturno", 0xFF1E4637, 0xFF6EE7B7, "📖"),
        // Jiwan
        CompanionOutfitDef("jiwan_knit", "jiwan", "Suéter Suave", "Minimal Plata", 0xFF64748B, 0xFFE2E8F0, "🌙"),
        CompanionOutfitDef("jiwan_moon", "jiwan", "Cárdigan Lunar", "Brillo Plata", 0xFF475569, 0xFFCBD5E1, "✨"),
        CompanionOutfitDef("jiwan_atelier", "jiwan", "Bufanda Estelar", "Otoño Suave", 0xFF334155, 0xFF94A3B8, "🤍"),
        // Dante
        CompanionOutfitDef("dante_royal", "dante", "Chaqueta Príncipe", "Elegante Azul", 0xFF3B5B8C, 0xFF93C5FD, "👑"),
        CompanionOutfitDef("dante_gala", "dante", "Traje Zafiro", "Gala Real", 0xFF1E3A8A, 0xFFBFDBFE, "💠"),
        CompanionOutfitDef("dante_street", "dante", "Bomber Azul", "Urbano Audaz", 0xFF2563EB, 0xFFE0F2FE, "⚡"),
        // J.T.
        CompanionOutfitDef("jt_casual", "jt", "Camisa Relajada", "Cálido Hogar", 0xFFB85050, 0xFFFCA5A5, "✒️"),
        CompanionOutfitDef("jt_cafe", "jt", "Chaleco Escritor", "Cafetería Tibia", 0xFF991B1B, 0xFFFECACA, "☕"),
        CompanionOutfitDef("jt_autumn", "jt", "Jersey Carmesí", "Tarde de Lluvia", 0xFFDC2626, 0xFFFEE2E2, "🍂")
    )

    // Muebles de posición fija en la habitación (Furniture)
    val furniture: List<FurnitureItem> = listOf(
        FurnitureItem("bed_lavender", "Cama Lavanda Nube", FurnitureSlot.BED, "Colcha acolchada con almohadas pastel.", primaryHex = 0xFFD8B4FE, accentHex = 0xFFA855F7),
        FurnitureItem("bed_jasper_nebula", "Cama Noche Estrellada", FurnitureSlot.BED, "Exclusiva de la Ruta Verdadera de Jasper.", isExclusiveTrueRoute = true, primaryHex = 0xFF6366F1, accentHex = 0xFFC084FC),
        FurnitureItem("bed_strawberry", "Cama Fresa Cream", FurnitureSlot.BED, "Dosel rosa suave con volantes.", priceCoins = 350, primaryHex = 0xFFF9A8D4, accentHex = 0xFFF472B6),

        FurnitureItem("wall_fairy_lights", "Guirnalda de Luces", FurnitureSlot.WALL, "Luces cálidas y pósters cozy.", primaryHex = 0xFFFDE68A, accentHex = 0xFFF59E0B),
        FurnitureItem("wall_pressed_flowers", "Cuadro Flores Prensadas", FurnitureSlot.WALL, "Marcos botánicos pastel.", priceCoins = 220, primaryHex = 0xFFFBCFE8, accentHex = 0xFF34D399),
        FurnitureItem("wall_royal_crest", "Tapiz Azul Real (Dante)", FurnitureSlot.WALL, "Exclusivo con Coronas de Dante.", primaryHex = 0xFF93C5FD, accentHex = 0xFF4F7CAC),
        FurnitureItem("none", "Espacio vacío", FurnitureSlot.WALL, "Deja este lugar despejado.", primaryHex = 0xFFE5E7EB, accentHex = 0xFF9CA3AF),

        FurnitureItem("plant_tulips", "Maceta de Tulipanes", FurnitureSlot.PLANT, "Tulipanes rosados junto a la ventana.", primaryHex = 0xFFF472B6, accentHex = 0xFF34D399),
        FurnitureItem("plant_monstera", "Monstera Maceta Lila", FurnitureSlot.PLANT, "Hojas verdes en cerámica pastel.", priceCoins = 190, primaryHex = 0xFF10B981, accentHex = 0xFFC084FC),
        FurnitureItem("none", "Espacio vacío", FurnitureSlot.PLANT, "Deja este lugar despejado.", primaryHex = 0xFFE5E7EB, accentHex = 0xFF9CA3AF),

        FurnitureItem("rug_cloud", "Alfombra Nube Esponjosa", FurnitureSlot.RUG, "Textura suave color crema rosado.", primaryHex = 0xFFFCE7F3, accentHex = 0xFFF9A8D4),
        FurnitureItem("rug_ribbon", "Alfombra Lacito Lavanda", FurnitureSlot.RUG, "Borde tejido con lazos.", priceCoins = 210, primaryHex = 0xFFE9D5FF, accentHex = 0xFFA855F7),
        FurnitureItem("rug_velvet_ruby", "Alfombra Terciopelo (J.T.)", FurnitureSlot.RUG, "Exclusiva con Plumas de J.T.", primaryHex = 0xFFFCA5A5, accentHex = 0xFFE06D6D),
        FurnitureItem("none", "Espacio vacío", FurnitureSlot.RUG, "Deja el suelo despejado.", primaryHex = 0xFFE5E7EB, accentHex = 0xFF9CA3AF),

        FurnitureItem("lamp_star", "Lámpara Estrella Cálida", FurnitureSlot.LAMP, "Brillo suave de mesita de noche.", primaryHex = 0xFFFDE047, accentHex = 0xFFF59E0B),
        FurnitureItem("lamp_bunny", "Lámpara Conejito", FurnitureSlot.LAMP, "Luz nocturna adorable.", priceCoins = 240, primaryHex = 0xFFFBCFE8, accentHex = 0xFFF472B6),
        FurnitureItem("lamp_luna_silver", "Lámpara Lunar (Jiwan)", FurnitureSlot.LAMP, "Exclusiva con Perlas de Jiwan.", primaryHex = 0xFFE2E8F0, accentHex = 0xFF9CA3AF),
        FurnitureItem("none", "Espacio vacío", FurnitureSlot.LAMP, "Deja la mesita despejada.", primaryHex = 0xFFE5E7EB, accentHex = 0xFF9CA3AF)
    )

    // Stickers / Accesorios móviles libres por la habitación
    val stickers: List<RoomStickerDef> = listOf(
        RoomStickerDef("stk_star_pillow", "Cojín Estrella", "⭐", "Cojines", 0xFFFEF3C7),
        RoomStickerDef("stk_boba", "Té Boba Fresa", "🧋", "Bebidas", 0xFFFCE7F3),
        RoomStickerDef("stk_cat", "Gatito Dormido", "🐱", "Mascotas", 0xFFF3E8FF),
        RoomStickerDef("stk_plush_bunny", "Conejito Peluche", "🐰", "Peluches", 0xFFFFE4E6),
        RoomStickerDef("stk_book", "Diario Secreto", "📓", "Escritorio", 0xFFEDE9FE),
        RoomStickerDef("stk_fairy_jar", "Frasco Estrellas", "✨", "Luces", 0xFFFEF9C3),
        RoomStickerDef("stk_flower_vase", "Florero Pastel", "🌷", "Flores", 0xFFFDF2F8, priceCoins = 120),
        RoomStickerDef("stk_macaron", "Torre Macarons", "🧁", "Postres", 0xFFFFEDD5, priceCoins = 140),
        RoomStickerDef("stk_sweet_ribbon", "Cinta de Johannes", "🎀", "Especial Chico", 0xFFFFEDD5, priceCoins = 60),
        RoomStickerDef("stk_matcha_set", "Juego de Té June", "🍵", "Especial Chico", 0xFFD1FAE5, priceCoins = 60)
    )

    fun ronnieSkinById(id: String): RonnieSkinDef =
        ronnieSkins.firstOrNull { it.id == id } ?: ronnieSkins.first()
    fun bannerPresetById(id: String): ProfileBannerPreset =
        profileBannerPresets.firstOrNull { it.id == id } ?: profileBannerPresets.first()
    fun garmentById(id: String): GarmentItem? = garments.firstOrNull { it.id == id }
    fun outfitById(id: String): OutfitBundle? = outfits.firstOrNull { it.id == id }
    fun outfitsForCompanion(companionId: String): List<CompanionOutfitDef> =
        companionOutfits.filter { it.companionId == companionId }

    fun companionOutfitById(id: String): CompanionOutfitDef =
        companionOutfits.firstOrNull { it.id == id } ?: companionOutfits.first()
    fun furnitureById(id: String): FurnitureItem? = furniture.firstOrNull { it.id == id }
    fun stickerById(id: String): RoomStickerDef? = stickers.firstOrNull { it.id == id }

    fun companionOutfitFor(companionId: String, entries: List<String>): CompanionOutfitDef {
        val allowed = outfitsForCompanion(companionId)
        val prefix = "$companionId:"
        val rawOutfitId = entries.firstOrNull { it.startsWith(prefix) }?.removePrefix(prefix)
        val matched = rawOutfitId?.let { id -> allowed.firstOrNull { it.id == id } }
        return matched ?: allowed.firstOrNull() ?: companionOutfitById("")
    }

    fun parsePlacedStickers(entries: List<String>): List<PlacedSticker> =
        entries.mapNotNull { raw ->
            val parts = raw.split(":")
            if (parts.size != 4) return@mapNotNull null
            val x = parts[2].toFloatOrNull()?.coerceIn(0.08f, 0.92f) ?: return@mapNotNull null
            val y = parts[3].toFloatOrNull()?.coerceIn(0.12f, 0.90f) ?: return@mapNotNull null
            PlacedSticker(parts[0], parts[1], x, y)
        }

    fun encodePlacedSticker(p: PlacedSticker): String =
        "${p.placementId}:${p.stickerId}:%.3f:%.3f".format(java.util.Locale.US, p.xRatio.coerceIn(0.08f, 0.92f), p.yRatio.coerceIn(0.12f, 0.90f))
}
