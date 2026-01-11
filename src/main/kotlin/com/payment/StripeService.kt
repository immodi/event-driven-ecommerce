package com.payment

import com.order.Order
import com.order.OrderItem
import com.stripe.Stripe
import com.stripe.model.checkout.Session
import com.stripe.param.checkout.SessionCreateParams
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class StripeService(
    @param:Value("\${stripe.secret-key}") private val secretKey: String,
    @param:Value("\${app.url}") private val appUrl: String,
) {
    init {
        Stripe.apiKey = secretKey
    }

    fun createCheckoutSession(
        order: Order,
        items: List<OrderItem>,
    ): String {
        val lineItems =
            items.map {
                SessionCreateParams.LineItem
                    .builder()
                    .setQuantity(it.quantity.toLong())
                    .setPriceData(
                        SessionCreateParams.LineItem.PriceData
                            .builder()
                            .setCurrency("usd")
                            .setUnitAmount((it.price * 100).toLong())
                            .setProductData(
                                SessionCreateParams.LineItem.PriceData.ProductData
                                    .builder()
                                    .setName(it.product?.name ?: throw RuntimeException("invalid product when checking out"))
                                    .build(),
                            ).build(),
                    ).build()
            }

        val userId = order.user?.id ?: throw IllegalStateException("Order has no user")
        val params =
            SessionCreateParams
                .builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("$appUrl/stripe/success?orderId=${order.id}")
                .setCancelUrl("$appUrl/cart")
                .addAllLineItem(lineItems)
                .putMetadata("orderId", order.id.toString())
                .putMetadata("userId", userId.toString())
                .build()

        val session = Session.create(params)
        return session.url
    }
}
