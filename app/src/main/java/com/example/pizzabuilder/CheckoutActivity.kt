package com.example.pizzabuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.pizzabuilder.databinding.ActivityCheckoutBinding
import com.example.pizzabuilder.databinding.ItemCheckoutLineBinding

/**
 * Экран оформления и оплаты заказа.
 * Пользователь выбирает доставку курьером или самовывоз,
 * видит итоговую сумму и подтверждает оплату.
 */
class CheckoutActivity : AppCompatActivity() {

    private var _binding: ActivityCheckoutBinding? = null
    private val binding get() = _binding!!

    private var deliveryMethod: DeliveryMethod = DeliveryMethod.COURIER

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // На экран оплаты нельзя попасть с пустой корзиной.
        if (CartRepository.isEmpty()) {
            ToastHelper.show(this, R.string.checkout_empty_cart)
            finish()
            return
        }

        _binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonBack.setOnClickListener { finish() }
        binding.cardCourier.setOnClickListener { selectDelivery(DeliveryMethod.COURIER) }
        binding.cardPickup.setOnClickListener { selectDelivery(DeliveryMethod.PICKUP) }
        binding.buttonPay.setOnClickListener { pay() }

        binding.textCourierPrice.text =
            getString(R.string.price_format, DeliveryMethod.COURIER.fee)

        renderOrderLines()
        selectDelivery(DeliveryMethod.COURIER)
    }

    /** Строки состава заказа и суммы. */
    private fun renderOrderLines() {
        binding.containerOrderLines.removeAllViews()

        CartRepository.snapshot().forEach { item ->
            val row = ItemCheckoutLineBinding.inflate(
                layoutInflater,
                binding.containerOrderLines,
                false
            )
            row.textName.text = item.title
            row.textQuantity.text = getString(R.string.checkout_quantity_format, item.quantity)
            row.textPrice.text = getString(R.string.price_format, item.totalPrice)
            binding.containerOrderLines.addView(row.root)
        }

        binding.textSubtotal.text =
            getString(R.string.price_format, CartRepository.totalPrice())
        updateTotals()
    }

    /** Подсвечивает выбранный способ получения и пересчитывает итог. */
    private fun selectDelivery(method: DeliveryMethod) {
        deliveryMethod = method

        binding.cardCourier.isSelected = method == DeliveryMethod.COURIER
        binding.cardPickup.isSelected = method == DeliveryMethod.PICKUP
        binding.radioCourier.isChecked = method == DeliveryMethod.COURIER
        binding.radioPickup.isChecked = method == DeliveryMethod.PICKUP

        val isCourier = method == DeliveryMethod.COURIER
        binding.addressBlock.isVisible = isCourier
        binding.textPickupNote.isVisible = !isCourier

        if (!isCourier) {
            binding.editAddress.error = null
        }

        updateTotals()
    }

    /** Итог зависит от стоимости доставки. */
    private fun updateTotals() {
        val subtotal = CartRepository.totalPrice()
        val fee = deliveryMethod.fee
        val total = subtotal + fee

        binding.textDeliveryFee.text = if (fee == 0) {
            getString(R.string.delivery_free)
        } else {
            getString(R.string.price_format, fee)
        }
        binding.textTotal.text = getString(R.string.price_format, total)
        binding.buttonPay.text = getString(R.string.checkout_pay_button, total)
    }

    /**
     * Проверяет адрес (для курьера) и открывает экран приготовления.
     * Корзина очищается только после успешной «оплаты».
     */
    private fun pay() {
        if (CartRepository.isEmpty()) {
            ToastHelper.show(this, R.string.checkout_empty_cart)
            finish()
            return
        }

        if (deliveryMethod == DeliveryMethod.COURIER && binding.editAddress.text.isNullOrBlank()) {
            binding.editAddress.error = getString(R.string.checkout_address_error)
            binding.editAddress.requestFocus()
            return
        }

        val total = CartRepository.totalPrice() + deliveryMethod.fee
        val orderNumber = (MIN_ORDER_NUMBER..MAX_ORDER_NUMBER).random()
        val address = binding.editAddress.text?.toString()?.trim().orEmpty()

        CartRepository.clear()

        ToastHelper.show(this, R.string.toast_payment_success)

        val intent = Intent(this, CookingActivity::class.java)
        intent.putExtra(ExtraKeys.ORDER_NUMBER, orderNumber)
        intent.putExtra(ExtraKeys.DELIVERY, deliveryMethod)
        intent.putExtra(ExtraKeys.TOTAL, total)
        intent.putExtra(ExtraKeys.ADDRESS, address)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    companion object {
        private const val MIN_ORDER_NUMBER = 1000
        private const val MAX_ORDER_NUMBER = 9999
    }
}
