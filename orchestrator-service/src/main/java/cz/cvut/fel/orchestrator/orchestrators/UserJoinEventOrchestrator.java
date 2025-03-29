//package cz.cvut.fel.orchestrator.orchestrators;
//
//import cz.cvut.fel.infrastructure.dto.kafka.commands.AddUserToChatCommand;
//import cz.cvut.fel.infrastructure.dto.kafka.commands.NotifyOrganizerCommand;
//import cz.cvut.fel.infrastructure.dto.kafka.events.JoinValidatedEvent;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class UserJoinEventOrchestrator {
//
//    private final KafkaTemplate<String, Object> kafkaTemplate;
//
//    @KafkaListener(topics = "join-validated-event", groupId = "orchestrator-service")
//    public void onJoinValidated(JoinValidatedEvent event) {
//        if (!event.isValid()) {
//            log.warn("❌ Join validation failed for user {} in event {}", event.userId(), event.eventId());
//            return;
//        }
//
//        log.info("✅ Join validated for user {} → proceeding with notification and chat", event.userId());
//
//        kafkaTemplate.send("notify-organizer-command", new NotifyOrganizerCommand(
//                event.userId(),
//                event.eventId()
//        ));
//
//        kafkaTemplate.send("add-user-to-chat-command", new AddUserToChatCommand(
//                event.userId(),
//                event.eventId()
//        ));
//    }
//
//
//    @KafkaListener(topics = "notification-sent-event", groupId = "orchestrator-service")
//    public void handleNotificationSent(NotificationSentEvent event) {
//        log.info("📨 Notification sent for user {} joining event {}", event.userId(), event.eventId());
//    }
//
//    @KafkaListener(topics = "user-added-to-chat-event", groupId = "orchestrator-service")
//    public void handleUserAddedToChat(UserAddedToChatEvent event) {
//        log.info("💬 User {} added to chat for event {}", event.userId(), event.eventId());
//
//        // Saga complete – you can emit a final event if needed
//        kafkaTemplate.send("saga-completed-event", new SagaCompletedEvent(
//                event.userId(), event.eventId(), "USER_JOINED_EVENT", event.timestamp()
//        ));
//    }
//
//}
//
//
