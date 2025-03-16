package com.application.stringapp.controller;

import com.application.stringapp.dto.SubscriptionDTO;
import com.application.stringapp.entity.Subscription;
import com.application.stringapp.repository.SubscriptionRepository;
import com.application.stringapp.service.JWTService;
import com.application.stringapp.service.SubscriptionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final JWTService jwtService;
    private final SubscriptionRepository subscriptionRepository;

    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribe(@Valid @RequestBody SubscriptionDTO subscriptionDTO,
            BindingResult bindingResult,
            HttpServletRequest request) {
        // Check for validation errors
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of("errors", errors));
        }

        String jwtToken = jwtService.extractJwtFromCookie(request);
        if (jwtToken == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Authentication required."));
        }

        String userId = (String) jwtService.getFieldFromToken(jwtToken, "userId");
        System.out.println("Extracted userId from token: " + userId);

        if (userId == null) {
            userId = jwtService.getusername(jwtToken);
            System.out.println("Using username instead: " + userId);
            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid authentication token."));
            }
        }

        try {
            Subscription subscription = subscriptionService.subscribeUser(userId, subscriptionDTO);
            return ResponseEntity.ok(subscription);
        } catch (Exception e) {
            System.out.println("Error occurred: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/test-send-email/{subscriptionId}")
    public ResponseEntity<?> testSendEmail(HttpServletRequest req, @PathVariable String subscriptionId) {
        try {
            // Extract JWT token from the cookie and get the user email
            String jwtToken = jwtService.extractJwtFromCookie(req);
            if (jwtToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Authentication required."));
            }

            String userEmail = jwtService.getEmail(jwtToken);
            if (userEmail == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Invalid or missing email from token."));
            }

            // Check if the subscription exists
            Optional<Subscription> subscriptionOpt = subscriptionRepository.findById(subscriptionId);
            if (subscriptionOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Subscription not found."));
            }

            // Check if the user has permission to access this subscription
            Subscription subscription = subscriptionOpt.get();
            String userId = (String) jwtService.getFieldFromToken(jwtToken, "userId");
            String username = jwtService.getusername(jwtToken);

            if (!subscription.getUserId().equals(userId) && !subscription.getUserName().equals(username)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "You don't have permission to access this subscription."));
            }

            // Send the reminder email
            subscriptionService.sendReminderEmail(userEmail, subscription);

            return ResponseEntity.ok(Map.of(
                    "message", "Test email sent successfully.",
                    "sentTo", userEmail,
                    "subscriptionType", subscription.getSubscriptionType()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to send email: " + e.getMessage()));
        }
    }
}
