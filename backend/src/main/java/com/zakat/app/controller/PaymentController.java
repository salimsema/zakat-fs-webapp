package com.zakat.app.controller;

import com.zakat.app.dto.request.PaymentRequest;
import com.zakat.app.dto.response.PaymentResponse;
import com.zakat.app.entity.User;
import com.zakat.app.service.AuthService;
import com.zakat.app.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final AuthService authService;

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(paymentService.getAllPayments(user));
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@AuthenticationPrincipal UserDetails userDetails, @Valid @RequestBody PaymentRequest request) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPayment(user, request));
    }
}
