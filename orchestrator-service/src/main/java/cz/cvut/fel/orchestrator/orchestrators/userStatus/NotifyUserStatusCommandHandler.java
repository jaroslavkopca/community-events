//package cz.cvut.fel.orchestrator.orchestrators.userStatus;
//
//import cz.cvut.fel.infrastructure.dto.kafka.events.UserStatusUpdatedEvent;
//import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
//import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.retry.annotation.Backoff;
//import org.springframework.retry.annotation.Recover;
//import org.springframework.retry.annotation.Retryable;
//import org.springframework.stereotype.Component;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class NotifyUserStatusCommandHandler {
//
//    private final RestClientFactory restClient;
//
//    @KafkaListener(topics = "notify-user-status-command", groupId = "orchestrator")
//    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
//    public void handleNotify(UserStatusUpdatedEvent event) {
//        ServiceResponse<Void> response = restClient.post("/notification/internal/user-status", event, Void.class);
//        log.info("✅ User status notification sent for user {}: {}", event.userId(), response.getHttpStatus());
//    }
//
//    @Recover
//    public void recoverNotify(Exception e, UserStatusUpdatedEvent event) {
//        log.error("❌ Notification failed for user {} after retries: {}", event.userId(), e.getMessage());
//        // Emit "notification-failed" or "user-status-saga-failed" if needed
//    }
//}
