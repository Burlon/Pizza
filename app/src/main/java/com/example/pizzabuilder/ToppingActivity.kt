package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import com.example.pizzabuilder.databinding.ActivityToppingBinding

/**
 * Экран 4 — выбор начинки и соуса.
 * Здесь собирается объект OrderData и рассчитывается итоговая стоимость.
 */
class ToppingActivity : AppCompatActivity() {

    private var _binding: ActivityToppingBinding? = null
    private val binding get() = _binding!!

    private lateinit var pizzaSize: PizzaSize
    private lateinit var doughType: DoughType

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityToppingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Восстанавливаем выбор предыдущих экранов.
        val size = IntentCompat.getSerializableExtra(
            intent,
            ExtraKeys.SIZE,
            PizzaSize::class.java
        )
        val dough = IntentCompat.getSerializableExtra(
            intent,
            ExtraKeys.DOUGH,
            DoughType::class.java
        )
        if (size == null || dough == null) {
            finish()
            return
        }
        pizzaSize = size
        doughType = dough

        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonBuildOrder.setOnClickListener { buildOrder() }
    }

    /**
     * Собирает отмеченные ингредиенты и выбранный соус,
     * затем открывает итоговый экран.
     */
    private fun buildOrder() {
        val selectedToppings = createToppingOptions()
            .filter { (checkBox, _) -> checkBox.isChecked }
            .map { (_, nameRes) -> getString(nameRes) }

        // Без начинки заказ не собираем — показываем подсказку.
        if (selectedToppings.isEmpty()) {
            ToastHelper.show(this, R.string.topping_empty_error)
            return
        }

        val sauce = when (binding.radioGroupSauce.checkedRadioButtonId) {
            R.id.radio_cheese -> Sauce.CHEESE
            R.id.radio_barbecue -> Sauce.BARBECUE
            else -> Sauce.TOMATO
        }

        val totalPrice = PriceCalculator.calculate(
            size = pizzaSize,
            dough = doughType,
            toppingsCount = selectedToppings.size,
            sauce = sauce
        )

        val order = OrderData(
            size = pizzaSize,
            dough = doughType,
            toppings = ArrayList(selectedToppings),
            sauce = sauce,
            totalPrice = totalPrice
        )

        val intent = Intent(this, SummaryActivity::class.java)
        intent.putExtra(ExtraKeys.ORDER, order)
        startActivity(intent)
    }

    /** Сопоставление чекбоксов с названиями ингредиентов. */
    private fun createToppingOptions(): List<Pair<CheckBox, Int>> {
        return listOf(
            binding.checkPepperoni to R.string.topping_pepperoni,
            binding.checkCheese to R.string.topping_cheese,
            binding.checkMushrooms to R.string.topping_mushrooms,
            binding.checkOlives to R.string.topping_olives,
            binding.checkBacon to R.string.topping_bacon,
            binding.checkOnion to R.string.topping_onion
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
