package com.application.stringapp.service;

import com.application.stringapp.dto.SubscriptionDTO;
import com.application.stringapp.entity.Subscription;
import com.application.stringapp.entity.UserEntity;
import com.application.stringapp.repository.SubscriptionRepository;
import com.application.stringapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public Subscription subscribeUser(String userIdentifier, SubscriptionDTO subscriptionDTO) {
        validateSubscriptionData(subscriptionDTO);

        Optional<UserEntity> userOptional = userRepository.findById(userIdentifier);
        if (userOptional.isEmpty()) {
            userOptional = userRepository.findByUsername(userIdentifier);
        }

        if (userOptional.isEmpty()) {
            throw new RuntimeException("User not found.");
        }

        UserEntity user = userOptional.get();

        Subscription subscription = new Subscription();
        subscription.setUserId(user.getId());
        subscription.setUserName(user.getUsername());
        subscription.setEmail(user.getEmail());
        subscription.setSubscriptionType(subscriptionDTO.getSubscriptionType());
        subscription.setSubscriptionName(subscriptionDTO.getSubscriptionName());
        subscription.setAmount(subscriptionDTO.getAmount());

        LocalDateTime startDate = LocalDateTime.now();
        subscription.setStartDate(startDate);

        LocalDateTime expiryDate = calculateExpiryDate(startDate, subscriptionDTO.getSubscriptionType());
        subscription.setExpiryDate(expiryDate);
        subscription.setActive(true);

        return subscriptionRepository.save(subscription);
    }

    private void validateSubscriptionData(SubscriptionDTO subscriptionDTO) {
        if (subscriptionDTO.getSubscriptionType() == null || subscriptionDTO.getSubscriptionType().isBlank()) {
            throw new IllegalArgumentException("Subscription type is required.");
        }
        if (subscriptionDTO.getSubscriptionName() == null || subscriptionDTO.getSubscriptionName().isBlank()) {
            throw new IllegalArgumentException("Subscription name is required.");
        }
        if (subscriptionDTO.getAmount() == null || subscriptionDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }

        // Validate subscription type is one of the accepted values
        String type = subscriptionDTO.getSubscriptionType().toLowerCase();
        if (!type.equals("yearly") && !type.equals("monthly") && !type.equals("weekly")) {
            throw new IllegalArgumentException("Invalid subscription type: " + type +
                    ". Valid types are: Yearly, Monthly, Weekly.");
        }
    }

    private LocalDateTime calculateExpiryDate(LocalDateTime startDate, String subscriptionType) {
        switch (subscriptionType.toLowerCase()) {
            case "yearly":
                return startDate.plusYears(1);
            case "monthly":
                return startDate.plusMonths(1);
            case "weekly":
                return startDate.plusWeeks(1);
            default:
                throw new IllegalArgumentException("Invalid subscription type: " + subscriptionType +
                        ". Valid types are: Yearly, Monthly, Weekly.");
        }
    }

    @Scheduled(cron = "0 0 10 * * ?")
    public void sendSubscriptionReminders() {
        LocalDateTime reminderThreshold = LocalDateTime.now().plusDays(3);
        List<Subscription> expiringSubscriptions = subscriptionRepository.findByIsActiveAndExpiryDateBefore(true,
                reminderThreshold);

        for (Subscription subscription : expiringSubscriptions) {
            emailService.sendEmail(
                    subscription.getEmail(),
                    "Subscription Renewal Reminder",
                    "<p>Dear " + subscription.getUserName() + ",</p><p>Your subscription for <b>"
                            + subscription.getSubscriptionType() +
                            "</b> is expiring soon on " + subscription.getExpiryDate() +
                            ".</p><p>Please renew to continue enjoying our service.</p>");
        }
    }

    public void sendReminderEmail(String email, Subscription subscription) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String formattedDate = subscription.getExpiryDate().format(formatter);

        emailService.sendEmail(
                email,
                "Subscription Reminder",
                "<p>Dear " + subscription.getUserName() + ",</p>" +
                        "<p>This is a Kind reminder about your <b>" + subscription.getSubscriptionName()
                        + "</b> subscription.</p>" +
                        "<p>Subscription type: <b>" + subscription.getSubscriptionType() + "</b></p>" +
                        "<p>Amount: <b>" + subscription.getAmount() + "</b></p>" +
                        "<p>Expiry date: <b>" + formattedDate + "</b></p>" +
                        "<p>Please renew before the expiry date to continue enjoying our service.</p>" +
                        "<p>Thank you for your continued support!</p>");
    }
}
