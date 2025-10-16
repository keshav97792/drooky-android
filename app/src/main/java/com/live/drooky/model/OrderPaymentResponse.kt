package com.live.drooky.model

data class OrderPaymentResponse(
    val body: Body? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
) {
    data class Body(
        val customer_id: String? = null,
        val ephemeralKey: EphemeralKey? = null,
        val paymentIntent: PaymentIntent? = null,
        val publishKey: String? = null
    ) {
        data class EphemeralKey(
            val associated_objects: List<AssociatedObject?>? = null,
            val created: Int? = null,
            val expires: Int? = null,
            val id: String? = null,
            val livemode: Boolean? = null,
            val `object`: String? = null,
            val secret: String? = null
        ) {
            data class AssociatedObject(
                val id: String? = null,
                val type: String? = null
            )
        }

        data class PaymentIntent(
            val amount: Int? = null,
            val amount_capturable: Int? = null,
            val amount_details: AmountDetails? = null,
            val amount_received: Int? = null,
            val application: Any? = null,
            val application_fee_amount: Any? = null,
            val automatic_payment_methods: Any? = null,
            val canceled_at: Any? = null,
            val cancellation_reason: Any? = null,
            val capture_method: String? = null,
            val client_secret: String? = null,
            val confirmation_method: String? = null,
            val created: Int? = null,
            val currency: String? = null,
            val customer: String? = null,
            val description: Any? = null,
            val excluded_payment_method_types: Any? = null,
            val id: String? = null,
            val invoice: Any? = null,
            val last_payment_error: Any? = null,
            val latest_charge: Any? = null,
            val livemode: Boolean? = null,
            val metadata: Metadata? = null,
            val next_action: Any? = null,
            val `object`: String? = null,
            val on_behalf_of: Any? = null,
            val payment_method: Any? = null,
            val payment_method_configuration_details: Any? = null,
            val payment_method_options: PaymentMethodOptions? = null,
            val payment_method_types: List<String?>? = null,
            val processing: Any? = null,
            val receipt_email: Any? = null,
            val review: Any? = null,
            val setup_future_usage: Any? = null,
            val shipping: Any? = null,
            val source: Any? = null,
            val statement_descriptor: Any? = null,
            val statement_descriptor_suffix: Any? = null,
            val status: String? = null,
            val transfer_data: Any? = null,
            val transfer_group: Any? = null
        ) {
            data class AmountDetails(
                val tip: Tip? = null
            ) {
                class Tip
            }

            class Metadata

            data class PaymentMethodOptions(
                val card: Card? = null
            ) {
                data class Card(
                    val installments: Any? = null,
                    val mandate_options: Any? = null,
                    val network: Any? = null,
                    val request_three_d_secure: String? = null
                )
            }
        }
    }
}