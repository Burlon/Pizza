package com.example.pizzabuilder

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import java.io.Serializable

/**
 * Готовая пицца из меню.
 * Тексты хранятся в ресурсах, цена и картинка — здесь.
 */
data class ReadyPizza(
    val id: String,
    @param:StringRes val nameRes: Int,
    @param:StringRes val descriptionRes: Int,
    val price: Int,
    @param:DrawableRes val imageRes: Int
)

/** Каталог готовых пицц главного экрана. */
object MenuRepository {

    val pizzas: List<ReadyPizza> = listOf(
        ReadyPizza(
            id = "margherita",
            nameRes = R.string.pizza_margherita_name,
            descriptionRes = R.string.pizza_margherita_description,
            price = 449,
            imageRes = R.drawable.pizza_margherita_photo
        ),
        ReadyPizza(
            id = "pepperoni",
            nameRes = R.string.pizza_pepperoni_name,
            descriptionRes = R.string.pizza_pepperoni_description,
            price = 549,
            imageRes = R.drawable.pizza_pepperoni_photo
        ),
        ReadyPizza(
            id = "four_cheese",
            nameRes = R.string.pizza_cheese_name,
            descriptionRes = R.string.pizza_cheese_description,
            price = 599,
            imageRes = R.drawable.pizza_quattro_photo
        ),
        ReadyPizza(
            id = "bbq",
            nameRes = R.string.pizza_bbq_name,
            descriptionRes = R.string.pizza_bbq_description,
            price = 649,
            imageRes = R.drawable.pizza_bbq_photo
        )
    )
}

/**
 * Позиция корзины. Одинаковые пиццы объединяются по id,
 * а количество хранится в изменяемом поле quantity.
 */
data class CartItem(
    val id: String,
    val title: String,
    val details: String,
    val unitPrice: Int,
    var quantity: Int,
    @param:DrawableRes val imageRes: Int
) : Serializable {

    val totalPrice: Int
        get() = unitPrice * quantity
}

/**
 * Корзина живёт в памяти процесса: экраны читают и меняют её
 * через единый объект, поэтому данные не теряются при переходах.
 */
object CartRepository {

    private val items = mutableListOf<CartItem>()

    fun snapshot(): List<CartItem> = items.toList()

    fun totalPrice(): Int = items.sumOf { it.totalPrice }

    fun totalCount(): Int = items.sumOf { it.quantity }

    fun isEmpty(): Boolean = items.isEmpty()

    fun findById(id: String): CartItem? = items.firstOrNull { it.id == id }

    fun add(item: CartItem) {
        val existing = findById(item.id)
        if (existing == null) {
            items.add(item)
        } else {
            existing.quantity += item.quantity
        }
    }

    fun addReadyPizza(pizza: ReadyPizza, title: String, details: String) {
        add(
            CartItem(
                id = "ready_${pizza.id}",
                title = title,
                details = details,
                unitPrice = pizza.price,
                quantity = 1,
                imageRes = pizza.imageRes
            )
        )
    }

    fun increase(id: String) {
        findById(id)?.let { it.quantity += 1 }
    }

    /** Уменьшает количество; на нуле позиция удаляется. */
    fun decrease(id: String) {
        val item = findById(id) ?: return
        if (item.quantity > 1) {
            item.quantity -= 1
        } else {
            items.remove(item)
        }
    }

    fun remove(id: String) {
        items.removeAll { it.id == id }
    }

    fun clear() {
        items.clear()
    }
}

/** Способ получения заказа и его стоимость. */
enum class DeliveryMethod(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    val fee: Int
) {
    COURIER(R.string.delivery_courier, R.string.delivery_courier_description, 149),
    PICKUP(R.string.delivery_pickup, R.string.delivery_pickup_description, 0)
}
