package com.eventtix.eventtix.service;

import com.eventtix.eventtix.dto.CreateOrderRequest;
import com.eventtix.eventtix.dto.OrderResponse;
import com.eventtix.eventtix.model.Event;
import com.eventtix.eventtix.repository.EventRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final RazorpayClient razorpayClient;
    private final EventRepository eventRepository;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    public PaymentService(RazorpayClient razorpayClient, EventRepository eventRepository) {
        this.razorpayClient = razorpayClient;
        this.eventRepository = eventRepository;
    }

    public OrderResponse createOrder(CreateOrderRequest request) throws Exception {
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        double totalAmount = event.getPrice() * request.getSeatIds().size();

        // Razorpay expects amount in the smallest currency unit (paise for INR)
        int amountInPaise = (int) Math.round(totalAmount * 100);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "receipt_" + System.currentTimeMillis());

        Order order = razorpayClient.orders.create(orderRequest);

        return new OrderResponse(
                order.get("id"),
                totalAmount,
                "INR",
                keyId
        );
    }

    public boolean verifySignature(String orderId, String paymentId, String signature) throws Exception {
        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", orderId);
        options.put("razorpay_payment_id", paymentId);
        options.put("razorpay_signature", signature);

        return Utils.verifyPaymentSignature(options, keySecret);
    }
}