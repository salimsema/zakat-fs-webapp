package com.zakat.app.controller;

import com.zakat.app.dto.request.ZakatCalculateRequest;
import com.zakat.app.dto.response.ZakatCalculationResponse;
import com.zakat.app.dto.response.ZakatSummaryResponse;
import com.zakat.app.entity.User;
import com.zakat.app.service.AuthService;
import com.zakat.app.service.ZakatCalculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zakat")
@RequiredArgsConstructor
public class ZakatCalculationController {

    private final ZakatCalculationService zakatCalculationService;
    private final AuthService authService;

    @PostMapping("/calculate")
    public ResponseEntity<ZakatCalculationResponse> calculateZakat(@AuthenticationPrincipal UserDetails userDetails, @Valid @RequestBody ZakatCalculateRequest request) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(zakatCalculationService.calculateZakat(user, request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<ZakatCalculationResponse>> getHistory(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(zakatCalculationService.getHistory(user));
    }

    @GetMapping("/current")
    public ResponseEntity<ZakatCalculationResponse> getCurrent(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(zakatCalculationService.getLatest(user));
    }

    @GetMapping("/summary")
    public ResponseEntity<ZakatSummaryResponse> getSummary(@AuthenticationPrincipal UserDetails userDetails) {
        User user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(zakatCalculationService.getSummary(user));
    }
}
