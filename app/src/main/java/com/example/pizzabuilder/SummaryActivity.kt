package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import com.example.pizzabuilder.databinding.ActivitySummaryBinding

/**
 * Экран 5 — итог заказа.
 * Показывает выбранную конфигурацию и стоимость, позволяет подтвердить заказ.
 */
class SummaryActivity : AppCompatActivity() {

    private var _binding: ActivitySummaryBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val order = IntentCompat.getSerializableExtra(
            intent,
            ExtraKeys.ORDER,
            OrderData::class.java
        )
        if (order == null) {
            finish()
            return
        }

        showOrder(order)

        // Собранная пицца попадает в корзину, дальше — оформление и оплата.
        binding.buttonConfirm.setOnClickListener {
            val details = buildOrderDetails(order)
            val cartItemId = "custom_${details.hashCode()}"

            // Повторное нажатие «Перейти к оплате» не должно дублировать позицию.
            if (CartRepository.findById(cartItemId) == null) {
                CartRepository.add(
                    CartItem(
                        id = cartItemId,
                        title = getString(R.string.custom_pizza_title),
                        details = details,
                        unitPrice = order.totalPrice,
                        quantity = 1,
                        imageRes = R.drawable.pizza_margherita_photo
                    )
                )
            }
            startActivity(Intent(this, CheckoutActivity::class.java))
        }

        // «Изменить» просто возвращает на предыдущий экран.
        binding.buttonChange.setOnClickListener { finish() }
    }

    /** Подробное описание собранной пиццы для корзины и оплаты. */
    private fun buildOrderDetails(order: OrderData): String {
        return listOf(
            getString(order.size.titleRes),
            getString(order.dough.titleRes),
            order.toppings.joinToString(separator = ", "),
            getString(order.sauce.titleRes)
        ).joinToString(separator = " · ")
    }

    /** Заполняет поля итогового экрана данными заказа. */
    private fun showOrder(order: OrderData) {
        binding.textSizeValue.text = getString(order.size.titleRes)
        binding.textDoughValue.text = getString(order.dough.titleRes)
        binding.textToppingsValue.text = order.toppings.joinToString(separator = ", ")
        binding.textSauceValue.text = getString(order.sauce.titleRes)
        binding.textTotalPrice.text = getString(R.string.price_format, order.totalPrice)
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
