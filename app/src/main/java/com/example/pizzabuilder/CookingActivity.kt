package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import com.example.pizzabuilder.databinding.ActivityCookingBinding

/**
 * Экран после оплаты: пицца начала готовиться.
 * Показывает номер заказа, статус, способ получения и время ожидания.
 */
class CookingActivity : AppCompatActivity() {

    private var _binding: ActivityCookingBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityCookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderNumber = intent.getIntExtra(ExtraKeys.ORDER_NUMBER, 0)
        val total = intent.getIntExtra(ExtraKeys.TOTAL, 0)
        val address = intent.getStringExtra(ExtraKeys.ADDRESS).orEmpty()
        val delivery = IntentCompat.getSerializableExtra(
            intent,
            ExtraKeys.DELIVERY,
            DeliveryMethod::class.java
        ) ?: DeliveryMethod.COURIER

        showOrder(orderNumber, total, delivery, address)

        binding.buttonHome.setOnClickListener { openHome() }
    }

    private fun showOrder(
        orderNumber: Int,
        total: Int,
        delivery: DeliveryMethod,
        address: String
    ) {
        binding.textOrderNumber.text = getString(R.string.cooking_order_number, orderNumber)
        binding.textTotal.text = getString(R.string.price_format, total)

        binding.textDelivery.text = if (delivery == DeliveryMethod.COURIER && address.isNotBlank()) {
            getString(
                R.string.cooking_delivery_details_format,
                getString(delivery.titleRes),
                address
            )
        } else {
            getString(delivery.titleRes)
        }

        binding.textEta.text = getString(
            if (delivery == DeliveryMethod.COURIER) {
                R.string.cooking_eta_courier
            } else {
                R.string.cooking_eta_pickup
            }
        )
    }

    /** Возврат на главный экран с очисткой промежуточных экранов. */
    private fun openHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }

    /** Системная кнопка «Назад» ведёт на главный экран, а не в пустую корзину. */
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        openHome()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
