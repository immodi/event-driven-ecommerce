package com.payment

import com.eventbus.EventBus
import com.eventbus.events.PaymentCompletedEvent
import com.fasterxml.jackson.databind.ObjectMapper
import com.order.OrderServiceInterface
import com.stripe.Stripe
import com.stripe.model.checkout.Session
import com.stripe.net.Webhook
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseBody

@Controller
@RequestMapping("/stripe")
class PaymentController(
    private val orderService: OrderServiceInterface,
    private val eventBus: EventBus,
    private val objectMapper: ObjectMapper, // Jackson
    @param:Value("\${stripe.webhook-key}") private val endpointSecret: String,
    @param:Value("\${stripe.secret-key}") private val stripeSecretKey: String,
) {
    init {
        Stripe.apiKey = stripeSecretKey
    }

    /**
     * Webhook endpoint: returns 200 for handled/unhandled events.
     * Throws (500) only when publishing to Kafka fails.
     */
    @PostMapping("/webhook")
    @ResponseBody
    fun stripeWebhook(
        @RequestBody payload: String,
        request: HttpServletRequest,
    ): ResponseEntity<String> {
        val sigHeader =
            request.getHeader("Stripe-Signature")
                ?: return ResponseEntity.badRequest().body("Missing Stripe-Signature header")

        val event =
            try {
                Webhook.constructEvent(payload, sigHeader, endpointSecret)
            } catch (e: Exception) {
                println("⚠️ Stripe signature verification failed: ${e.message}")
                return ResponseEntity.status(400).body("Signature verification failed")
            }

        try {
            when (event.type) {
                "checkout.session.completed" -> {
                    handleCheckoutSessionCompleted(event, payload)
                    return ResponseEntity.ok("checkout.session.completed processed")
                }

                // For other events, log and return 200 so Stripe won't keep retrying.
                else -> {
                    println("Received unhandled Stripe event type: ${event.type}")
                    return ResponseEntity.ok("Unhandled event type: ${event.type}")
                }
            }
        } catch (e: Exception) {
            // Re-throw (return 500) only if processing truly failed (e.g. Kafka publish failure)
            println("Error processing Stripe event ${event.id} (${event.type}): ${e.message}")
            throw e
        }
    }

    private fun handleCheckoutSessionCompleted(
        event: com.stripe.model.Event,
        rawPayload: String,
    ) {
        // Try to get the object from the SDK deserializer
        val stripeObjOptional = event.dataObjectDeserializer.`object`

        // Obtain a full Session reliably:
        val session: Session =
            if (stripeObjOptional.isPresent) {
                val obj = stripeObjOptional.get()
                obj as? Session ?: run {
                    // If it's not a Session, we try to get the ID via JSON
                    val node = objectMapper.valueToTree<com.fasterxml.jackson.databind.JsonNode>(obj)
                    val id =
                        node.path("id").asText(null)
                            ?: throw IllegalStateException("Stripe object missing id")
                    Session.retrieve(id)
                }
            } else {
                // Deserializer failed; parse raw payload to extract ID
                val node = objectMapper.readTree(rawPayload)
                val id =
                    node
                        .path("data")
                        .path("object")
                        .path("id")
                        .asText(null)
                        ?: throw IllegalStateException("Failed to extract session id from webhook payload")
                Session.retrieve(id)
            }
        // Extract metadata and fields (fail-fast if required)
        val orderId =
            session.metadata["orderId"]?.toLongOrNull()
                ?: throw IllegalStateException("Stripe session missing orderId in metadata")
        val userId =
            session.metadata["userId"]?.toLongOrNull()
                ?: throw IllegalStateException("Stripe session missing userId in metadata")
        val transactionId = session.id ?: throw IllegalStateException("Session missing id")
        val amount =
            session.amountTotal?.toBigDecimal()?.movePointLeft(2)
                ?: throw IllegalStateException("Session missing amountTotal")

        val paymentEvent =
            PaymentCompletedEvent(
                aggregateId = orderId,
                orderId = orderId,
                userId = userId,
                transactionId = transactionId,
                amount = amount,
            )

        println("Publishing payment event: $paymentEvent")

        // Use synchronous publish so failures surface as exceptions
        try {
            eventBus.publish("payment-events", paymentEvent)
            println("✅ Published PaymentCompletedEvent for order $orderId")
        } catch (ex: Exception) {
            println("❌ Failed to publish PaymentCompletedEvent for order $orderId: ${ex.message}")
            throw IllegalStateException("Failed to publish PaymentCompletedEvent to Kafka", ex)
        }
    }

    // Renders Thymeleaf success view
    @GetMapping("/success")
    fun stripeSuccess(
        @RequestParam orderId: Long,
    ): String {
        orderService.getOrderById(orderId) ?: throw IllegalArgumentException("Order not found: $orderId")
        return "payment/payment_success"
    }
}
