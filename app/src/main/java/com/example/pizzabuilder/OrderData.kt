package com.example.pizzabuilder

import androidx.annotation.StringRes
import java.io.Serializable

/**
 * Р Р°Р·РјРµСЂ РїРёС†С†С‹.
 * Р’ СЂРµСЃСѓСЂСЃР°С… С…СЂР°РЅСЏС‚СЃСЏ С‚РѕР»СЊРєРѕ С‚РµРєСЃС‚С‹, Р° РЅР°РґР±Р°РІРєР° Рє С†РµРЅРµ вЂ” Р·РґРµСЃСЊ,
 * С‡С‚РѕР±С‹ РІ РєРѕРґРµ РЅРµ Р±С‹Р»Рѕ В«РјР°РіРёС‡РµСЃРєРёС… С‡РёСЃРµР»В».
 */
enum class PizzaSize(
    @param:StringRes val titleRes: Int,
    @param:StringRes val diameterRes: Int,
    val extraPrice: Int
) {
    SMALL(R.string.size_small_name, R.string.size_small_diameter, 0),
    MEDIUM(R.string.size_medium_name, R.string.size_medium_diameter, 60),
    LARGE(R.string.size_large_name, R.string.size_large_diameter, 120)
}

/** Р’Р°СЂРёР°РЅС‚ С‚РµСЃС‚Р°. */
enum class DoughType(
    @param:StringRes val titleRes: Int,
    val extraPrice: Int
) {
    TRADITIONAL(R.string.dough_traditional_name, 0),
    THIN(R.string.dough_thin_name, 30)
}

/** Р’Р°СЂРёР°РЅС‚ СЃРѕСѓСЃР°. */
enum class Sauce(
    @param:StringRes val titleRes: Int,
    val extraPrice: Int
) {
    TOMATO(R.string.sauce_tomato, 0),
    CHEESE(R.string.sauce_cheese, 40),
    BARBECUE(R.string.sauce_barbecue, 50)
}

/**
 * Р“РѕС‚РѕРІР°СЏ РєРѕРЅС„РёРіСѓСЂР°С†РёСЏ Р·Р°РєР°Р·Р°.
 * РџРµСЂРµРґР°С‘С‚СЃСЏ РјРµР¶РґСѓ СЌРєСЂР°РЅР°РјРё С‡РµСЂРµР· Intent РєР°Рє Serializable-РѕР±СЉРµРєС‚.
 */
data class OrderData(
    val size: PizzaSize,
    val dough: DoughType,
    val toppings: ArrayList<String>,
    val sauce: Sauce,
    val totalPrice: Int
) : Serializable

/** РљР»СЋС‡Рё РґР»СЏ Intent.putExtra(), С‡С‚РѕР±С‹ РЅРµ РґСѓР±Р»РёСЂРѕРІР°С‚СЊ СЃС‚СЂРѕРєРё РІ Activity. */
object ExtraKeys {
    const val SIZE = "extra_size"
    const val DOUGH = "extra_dough"
    const val ORDER = "extra_order"
    const val ORDER_NUMBER = "extra_order_number"
    const val DELIVERY = "extra_delivery"
    const val TOTAL = "extra_total"
    const val ADDRESS = "extra_address"
}

/** Р•РґРёРЅР°СЏ С‚РѕС‡РєР° СЂР°СЃС‡С‘С‚Р° СЃС‚РѕРёРјРѕСЃС‚Рё Р·Р°РєР°Р·Р°. */
object PriceCalculator {
    private const val BASE_PRICE = 300
    private const val TOPPING_PRICE = 50

    fun calculate(
        size: PizzaSize,
        dough: DoughType,
        toppingsCount: Int,
        sauce: Sauce
    ): Int {
        return BASE_PRICE +
                size.extraPrice +
                dough.extraPrice +
                toppingsCount * TOPPING_PRICE +
                sauce.extraPrice
    }
}

