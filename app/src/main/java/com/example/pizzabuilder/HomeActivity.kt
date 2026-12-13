package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.pizzabuilder.databinding.ActivityHomeBinding
import com.example.pizzabuilder.databinding.ItemReadyPizzaBinding
import java.util.Locale

/**
 * Главный экран приложения.
 * Отсюда пользователь выбирает конструктор пиццы или готовую пиццу,
 * а также открывает корзину.
 */
class HomeActivity : AppCompatActivity() {

    private var _binding: ActivityHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonConstructor.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Прокручиваем к списку готовых пицц на этом же экране.
        binding.buttonReadyMenu.setOnClickListener {
            binding.scrollHome.smoothScrollTo(0, binding.textMenuTitle.top)
        }

        binding.buttonCart.setOnClickListener { openCart() }
        binding.cartBar.setOnClickListener { openCart() }

        bindReadyPizzas()
    }

    override fun onResume() {
        super.onResume()
        updateCartState()
    }

    /** Заполняет четыре карточки готовых пицц из каталога. */
    private fun bindReadyPizzas() {
        val cards: List<ItemReadyPizzaBinding> = listOf(
            binding.cardPizza1,
            binding.cardPizza2,
            binding.cardPizza3,
            binding.cardPizza4
        )
        val pizzas = MenuRepository.pizzas

        cards.forEachIndexed { index, card ->
            val pizza = pizzas[index]
            card.imagePizza.setImageResource(pizza.imageRes)
            card.textName.text = getString(pizza.nameRes)
            card.textDescription.text = getString(pizza.descriptionRes)
            card.textPrice.text = getString(R.string.price_format, pizza.price)

            // «Хит» показываем только у двух позиций.
            card.textBadge.isVisible = index == 0 || index == 3

            card.buttonAdd.setOnClickListener {
                CartRepository.addReadyPizza(
                    pizza = pizza,
                    title = getString(pizza.nameRes),
                    details = getString(R.string.pizza_ready_details)
                )
                updateCartState()
                ToastHelper.show(this, R.string.toast_added_to_cart)
            }
        }
    }

    /** Счётчик на иконке и нижняя панель корзины. */
    private fun updateCartState() {
        val count = CartRepository.totalCount()

        binding.textCartBadge.isVisible = count > 0
        binding.textCartBadge.text = String.format(Locale.getDefault(), "%d", count)

        binding.cartBar.isVisible = count > 0
        if (count > 0) {
            binding.textCartCount.text = resources.getQuantityString(
                R.plurals.cart_items_count,
                count,
                count
            )
            binding.textCartTotal.text =
                getString(R.string.price_format, CartRepository.totalPrice())
        }
    }

    private fun openCart() {
        startActivity(Intent(this, CartActivity::class.java))
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
