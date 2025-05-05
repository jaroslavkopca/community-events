package cvut.fel.cz.chat.service;

import cvut.fel.cz.chat.model.Participant;
import cvut.fel.cz.chat.repository.ParticipantRepository;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParticipantService {

    @Resource private ParticipantRepository participantRepository;
    @Resource private RestClientFactory restClient;

    /**
     * Retrieve an existing chat participant by user ID.
     *
     * @param userId user ID
     * @return participant or exception if not found
     */
    public Participant getParticipant(Long userId) {
        return participantRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Chat participant not found for user ID: " + userId));
    }

    /**
     * Ensure all participant IDs exist in the local participant store.
     * If not, attempt to fetch and create them from the core service.
     *
     * @param participantIds user IDs to validate
     * @return list of valid user IDs
     */
    public List<Long> fetchChatParticipants(List<Long> participantIds) {
        return participantIds.stream()
                .map(this::ensureParticipantExists)
                .flatMap(Optional::stream)
                .collect(Collectors.toList());
    }

    /**
     * Ensure a single participant exists, creating from core-service if missing.
     *
     * @param userId user ID to validate
     * @return Optional of valid user ID
     */
    private Optional<Long> ensureParticipantExists(Long userId) {
        if (participantRepository.existsByUserId(userId)) {
            return Optional.of(userId);
        }

        Participant created = fetchAndCreateParticipant(userId);
        return created != null ? Optional.of(created.getUserId()) : Optional.empty();
    }

    /**
     * Fetch user from core service and store as participant.
     *
     * @param userId user ID to fetch
     * @return created participant, or null on failure
     */
    private Participant fetchAndCreateParticipant(Long userId) {
        String url = "/api/core/users/" + userId;
        try {
            ServiceResponse<UserDTO> response = restClient.get(url, UserDTO.class);

            if (response.isSuccess() && response.getPayload() != null) {
                UserDTO user = response.getPayload();
                Participant participant = new Participant(
                        user.getId(),
                        user.getUsername(),
                        user.getAvatarUrl(),
                        user.getStatus()
                );
                return participantRepository.save(participant);
            }

            log.warn("User not found in core service for ID: {}", userId);
        } catch (Exception e) {
            log.error("Failed to fetch user {} from core service", userId, e);
        }

        return null;
    }
}
