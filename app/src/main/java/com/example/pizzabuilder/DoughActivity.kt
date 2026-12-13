package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import com.example.pizzabuilder.databinding.ActivityDoughBinding

/**
 * Экран 3 — выбор теста.
 * Получает размер из предыдущего экрана и передаёт его дальше вместе с тестом.
 */
class DoughActivity : AppCompatActivity() {

    private var _binding: ActivityDoughBinding? = null
    private val binding get() = _binding!!

    private var selectedDough: DoughType? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityDoughBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Размер обязателен: без него экран не имеет смысла.
        val size = IntentCompat.getSerializableExtra(
            intent,
            ExtraKeys.SIZE,
            PizzaSize::class.java
        )
        if (size == null) {
            finish()
            return
        }

        binding.buttonBack.setOnClickListener { finish() }

        binding.cardTraditional.setOnClickListener {
            selectDough(DoughType.TRADITIONAL)
        }
        binding.cardThin.setOnClickListener {
            selectDough(DoughType.THIN)
        }

        binding.buttonNext.setOnClickListener {
            val dough = selectedDough ?: return@setOnClickListener
            val nextIntent = Intent(this, ToppingActivity::class.java)
            nextIntent.putExtra(ExtraKeys.SIZE, size)
            nextIntent.putExtra(ExtraKeys.DOUGH, dough)
            startActivity(nextIntent)
        }

        updateNextButton()
    }

    /** Подсвечивает выбранный вариант и обновляет подпись под карточками. */
    private fun selectDough(dough: DoughType) {
        selectedDough = dough

        binding.cardTraditional.isSelected = dough == DoughType.TRADITIONAL
        binding.cardThin.isSelected = dough == DoughType.THIN

        binding.textSelection.text = getString(
            R.string.dough_selected_format,
            getString(dough.titleRes)
        )
        binding.textSelection.isVisible = true

        updateNextButton()
    }

    private fun updateNextButton() {
        val hasSelection = selectedDough != null
        binding.buttonNext.isEnabled = hasSelection
        binding.buttonNext.alpha = if (hasSelection) 1f else DISABLED_BUTTON_ALPHA
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        private const val DISABLED_BUTTON_ALPHA = 0.5f
    }
}
