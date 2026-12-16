package com.example.ronniepad.data.catalog

import com.example.ronniepad.model.InGameShopItem
import com.example.ronniepad.model.ShopPackDef

object ShopCatalog {
    // Google Play Billing product IDs (configure matching SKUs in Play Console)
    val iapPacks: List<ShopPackDef> = listOf(
        ShopPackDef(
            productId = "ronniepad_gems_120",
            title = "Bolsita de Gemas ♡",
            subtitle = "+120 Gemas y +30 Energía",
            fallbackPriceLabel = "$0.99 USD",
            gemsAmount = 120L,
            coinsAmount = 0L,
            energyAmount = 30L
        ),
        ShopPackDef(
            productId = "ronniepad_gems_400",
            title = "Cofre Pastel",
            subtitle = "+400 Gemas y +1,000 Monedas",
            fallbackPriceLabel = "$2.99 USD",
            gemsAmount = 400L,
            coinsAmount = 1000L,
            energyAmount = 0L
        ),
        ShopPackDef(
            productId = "ronniepad_cozy_bundle",
            title = "Pack Cozy Supremo",
            subtitle = "+900 Gemas, +2,500 Monedas y +100 Energía",
            fallbackPriceLabel = "$4.99 USD",
            gemsAmount = 900L,
            coinsAmount = 2500L,
            energyAmount = 100L
        )
    )

    // Optional cosmetic items purchasable with earned in-game coins
    val coinShopItems: List<InGameShopItem> = listOf(
        InGameShopItem("shop_outfit_lav", "outfit_lavender_study", "outfit", "Atuendo Tarde Lavanda", "Cárdigan lavanda + horquilla zanahoria.", 320),
        InGameShopItem("shop_bed_straw", "bed_strawberry", "furniture", "Cama Fresa Cream", "Dosel rosa suave para My Room.", 350),
        InGameShopItem("shop_wall_flowers", "wall_pressed_flowers", "furniture", "Cuadro Flores Prensadas", "Decoración botánica pastel.", 220),
        InGameShopItem("shop_plant_monstera", "plant_monstera", "furniture", "Monstera Maceta Lila", "Planta acogedora de interior.", 190),
        InGameShopItem("shop_rug_ribbon", "rug_ribbon", "furniture", "Alfombra Lacito Lavanda", "Alfombra tejida con lazos.", 210),
        InGameShopItem("shop_lamp_bunny", "lamp_bunny", "furniture", "Lámpara Conejito", "Luz nocturna adorable.", 240),
        InGameShopItem("shop_stk_vase", "stk_flower_vase", "sticker", "Florero Pastel (Sticker)", "Accesorio móvil para decorar libremente.", 120),
        InGameShopItem("shop_stk_macaron", "stk_macaron", "sticker", "Torre Macarons (Sticker)", "Accesorio dulce movible por la habitación.", 140)
    )

    // Ítems especiales que solo se compran con la moneda especial de cada chico
    val specialBoyShopItems: List<InGameShopItem> = listOf(
        InGameShopItem("sp_jasper_bed", "bed_jasper_nebula", "furniture", "Cama Noche Estrellada", "Diseño exclusivo de Jasper.", 90, currencyCompanionId = "jasper"),
        InGameShopItem("sp_jasper_outfit", "outfit_couple_jasper", "outfit", "Conjunto Pareja Jasper", "Vestuario especial de Jasper para Ronnie.", 110, currencyCompanionId = "jasper"),
        InGameShopItem("sp_johannes_ribbon", "stk_sweet_ribbon", "sticker", "Cinta de Johannes (Sticker)", "Accesorio dulce exclusivo de Johannes.", 60, currencyCompanionId = "johannes"),
        InGameShopItem("sp_june_tea", "stk_matcha_set", "sticker", "Juego de Té June (Sticker)", "Accesorio sereno exclusivo de June.", 60, currencyCompanionId = "june"),
        InGameShopItem("sp_jiwan_lamp", "lamp_luna_silver", "furniture", "Lámpara Lunar de Jiwan", "Brillo plateado exclusivo de Jiwan.", 75, currencyCompanionId = "jiwan"),
        InGameShopItem("sp_dante_wall", "wall_royal_crest", "furniture", "Tapiz Azul Real (Dante)", "Decoración noble exclusiva de Dante.", 80, currencyCompanionId = "dante"),
        InGameShopItem("sp_jt_rug", "rug_velvet_ruby", "furniture", "Alfombra Terciopelo (J.T.)", "Textura cálida exclusiva de J.T.", 75, currencyCompanionId = "jt")
    )

    val promoCodes: Map<String, Triple<Long, Long, Long>> = mapOf(
        // code -> (coins, gems, energy)
        "RONNIEPAD" to Triple(300L, 60L, 25L),
        "COZYGIFT" to Triple(500L, 40L, 30L),
        "JASPERLOVE" to Triple(200L, 100L, 20L)
    )
}
