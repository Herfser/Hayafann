package com.example.hayyafann.utils

import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hayyafann.R
import com.example.hayyafann.models.ArtPiece
import com.example.hayyafann.models.Order
import com.example.hayyafann.models.Payment
import com.example.hayyafann.mpesa.MpesaConfig
import com.example.hayyafann.mpesa.MpesaRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

/**
 * Centralizes the Mpesa purchase flow so it can be reused by both
 * the 2D Buyer gallery and the Unity-triggered flow.
 */
object PurchaseCoordinator {
    private val firestore: FirebaseFirestore = FirebaseManager.firestore

    fun startPurchaseFlow(activity: AppCompatActivity, artPiece: ArtPiece) {
        if (!MpesaConfig.isConfigured) {
            Toast.makeText(activity, R.string.missing_mpesa_config, Toast.LENGTH_LONG).show()
            return
        }

        val input = EditText(activity).apply {
            hint = activity.getString(R.string.enter_phone_number)
            inputType = InputType.TYPE_CLASS_PHONE
        }

        AlertDialog.Builder(activity)
            .setTitle("${activity.getString(R.string.purchase)} ${artPiece.title.orFallbackName()}")
            .setMessage(
                activity.getString(
                    R.string.purchase_dialog_message,
                    String.format(Locale.getDefault(), "%.2f", artPiece.price)
                )
            )
            .setView(input)
            .setPositiveButton(R.string.pay) { _, _ ->
                val phoneNumber = input.text.toString().trim()
                if (phoneNumber.isEmpty()) {
                    Toast.makeText(activity, R.string.enter_phone_number, Toast.LENGTH_SHORT).show()
                } else if (!isValidPhone(phoneNumber)) {
                    Toast.makeText(activity, R.string.invalid_phone_number, Toast.LENGTH_SHORT).show()
                } else {
                    processPayment(activity, artPiece, phoneNumber)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun isValidPhone(phone: String): Boolean =
        phone.matches(Regex("^2547\\d{8}\$"))

    private fun processPayment(activity: AppCompatActivity, artPiece: ArtPiece, phoneNumber: String) {
        val userId = FirebaseManager.getCurrentUserId()
        if (userId == null) {
            Toast.makeText(activity, R.string.failed_to_load_user_profile, Toast.LENGTH_SHORT).show()
            return
        }

        val orderId = UUID.randomUUID().toString()
        val paymentId = UUID.randomUUID().toString()

        val order = Order(
            orderId = orderId,
            buyerId = userId,
            artistId = artPiece.artistId,
            artId = artPiece.artId,
            artTitle = artPiece.title.orFallbackName(),
            amount = artPiece.price,
            status = "pending",
            createdAt = System.currentTimeMillis()
        )

        val payment = Payment(
            paymentId = paymentId,
            orderId = orderId,
            buyerId = userId,
            artistId = artPiece.artistId,
            amount = artPiece.price,
            status = "pending",
            phoneNumber = phoneNumber,
            createdAt = System.currentTimeMillis()
        )

        firestore.collection("orders").document(orderId).set(order)
        firestore.collection("payments").document(paymentId).set(payment)

        Toast.makeText(activity, R.string.processing_payment, Toast.LENGTH_SHORT).show()

        CoroutineScope(Dispatchers.IO).launch {
            val result = MpesaRepository.initiateStkPush(
                phoneNumber = phoneNumber,
                amount = artPiece.price,
                accountReference = artPiece.title.orFallbackName(),
                description = "Purchase for ${artPiece.title.orFallbackName()}"
            )

            withContext(Dispatchers.Main) {
                result.onSuccess { response ->
                    val success = response.isAccepted()
                    val updates = hashMapOf<String, Any>(
                        "status" to if (success) "stk_push_sent" else "failed",
                        "mpesaReference" to (response.checkoutRequestId ?: ""),
                        "checkoutRequestId" to (response.checkoutRequestId ?: ""),
                        "merchantRequestId" to (response.merchantRequestId ?: ""),
                        "responseDescription" to (response.responseDescription ?: "")
                    )
                    firestore.collection("payments").document(paymentId).update(updates)
                    firestore.collection("orders").document(orderId)
                        .update("status", if (success) "stk_push_sent" else "failed")

                    val message = when {
                        success -> response.customerMessage ?: activity.getString(R.string.mpesa_prompt_sent)
                        else -> response.responseDescription ?: activity.getString(R.string.failed_to_process_payment)
                    }
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
                }.onFailure { error ->
                    firestore.collection("orders").document(orderId).update("status", "failed")
                    firestore.collection("payments").document(paymentId)
                        .update(
                            mapOf(
                                "status" to "failed",
                                "responseDescription" to (error.message ?: "Error")
                            )
                        )
                    Toast.makeText(
                        activity,
                        error.message ?: activity.getString(R.string.failed_to_process_payment),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun String?.orFallbackName(): String = if (isNullOrBlank()) "Artwork" else this
}

