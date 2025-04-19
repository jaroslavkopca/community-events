package cz.cvut.fel.infrastructure.kafka.template;

import jakarta.annotation.Resource;
import java.nio.charset.StandardCharsets;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class SecureKafkaTemplate {

    @Resource
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void send(String topic, Object payload) {
        kafkaTemplate.send(buildSecureRecord(topic, payload));
    }

    public void send(String topic, String key, Object payload) {
        kafkaTemplate.send(buildSecureRecord(topic, key, payload));
    }

    private ProducerRecord<String, Object> buildSecureRecord(String topic, Object payload) {
        return buildSecureRecord(topic, null, payload);
    }

    private ProducerRecord<String, Object> buildSecureRecord(String topic, String key, Object payload) {
        RecordHeaders headers = new RecordHeaders();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            String token = jwtAuth.getToken().getTokenValue();
            headers.add("Authorization", ("Bearer " + token).getBytes(StandardCharsets.UTF_8));
        }

        return new ProducerRecord<>(topic, null, key, payload, headers);
    }

}
