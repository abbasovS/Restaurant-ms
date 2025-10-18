package com.example.taskmenu;

import com.example.taskmenu.dto.request.PaymentRequest;
import com.example.taskmenu.dto.response.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "TaskMenu",
        url = "https://payment-texnoera.onrender.com"
)

public interface PaymentClient {
    @PostMapping("v1/payments")
    PaymentResponse createPayment(@RequestBody PaymentRequest paymentRequest);
}

