package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.pizzabuilder.databinding.ActivityCartBinding
import com.example.pizzabuilder.databinding.ItemCartBinding
import java.util.Locale

/**
 * Экран корзины.
 * Показывает добавленные пиццы, позволяет менять количество
 * и перейти к оформлению заказа.
 */
class CartActivity : AppCompatActivity() {

    private var _binding: ActivityCartBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonBack.setOnClickListener { finish() }

        binding.buttonEmptyMenu.setOnClickListener { finish() }

        binding.buttonCheckout.setOnClickListener {
            if (CartRepository.isEmpty()) {
                return@setOnClickListener
            }
            startActivity(Intent(this, CheckoutActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        renderCart()
    }

    /** Перерисовывает список после каждого изменения количества. */
    private fun renderCart() {
        val items = CartRepository.snapshot()

        binding.containerItems.removeAllViews()
        binding.emptyState.isVisible = items.isEmpty()
        binding.bottomSummary.isVisible = items.isNotEmpty()

        items.forEach { item ->
            val row = ItemCartBinding.inflate(layoutInflater, binding.containerItems, false)
            row.imagePizza.setImageResource(item.imageRes)
            row.textTitle.text = item.title
            row.textDetails.text = item.details
            row.textQuantity.text = String.format(Locale.getDefault(), "%d", item.quantity)
            row.textPrice.text = getString(R.string.price_format, item.totalPrice)

            row.buttonMinus.setOnClickListener {
                CartRepository.decrease(item.id)
                renderCart()
            }
            row.buttonPlus.setOnClickListener {
                CartRepository.increase(item.id)
                renderCart()
            }
            row.buttonRemove.setOnClickListener {
                CartRepository.remove(item.id)
                renderCart()
            }

            binding.containerItems.addView(row.root)
        }

        binding.textTotal.text = getString(R.string.price_format, CartRepository.totalPrice())
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
