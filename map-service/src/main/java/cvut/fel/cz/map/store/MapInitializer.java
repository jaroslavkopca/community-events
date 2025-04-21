package cvut.fel.cz.map.store;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class MapInitializer {

    @Resource
    private MapStore store;

    @Resource
    private RestClientFactory restClient;

    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /**
     * Runs every 5 seconds until users and events are successfully loaded.
     */
    @Scheduled(fixedDelay = 5000)
    public void attemptInitialization() {
        if (initialized.get()) return;

        log.info("[MapInitializer] Trying to load map data...");

        boolean usersOk = loadUsers();
        boolean eventsOk = loadEvents();

        if (usersOk && eventsOk) {
            initialized.set(true);
            log.info("[MapInitializer] Successfully loaded map data.");
        } else {
            log.warn("[MapInitializer] Map data not fully loaded yet. Will retry...");
        }
    }

    private boolean loadUsers() {
        try {
            ServiceResponse<List<UserDTO>> response = restClient.getList("/api/core/users", UserDTO.class);
            if (response.isSuccess() && response.getPayload() != null) {
                response.getPayload().forEach(store::updateUser);
                return true;
            }
            log.warn("[MapInitializer] Failed to load users: {}", response.getMessages());
        } catch (Exception e) {
            log.error("[MapInitializer] Exception during user load: {}", e.getMessage(), e);
        }
        return false;
    }

    private boolean loadEvents() {
        try {
            ServiceResponse<List<EventDTO>> response = restClient.getList("/api/core/events", EventDTO.class);
            if (response.isSuccess() && response.getPayload() != null) {
                response.getPayload().forEach(store::updateEvent);
                return true;
            }
            log.warn("[MapInitializer] Failed to load events: {}", response.getMessages());
        } catch (Exception e) {
            log.error("[MapInitializer] Exception during event load: {}", e.getMessage(), e);
        }
        return false;
    }

}
