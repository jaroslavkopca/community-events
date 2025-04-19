package cvut.fel.cz.map.store;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MapInitializer implements ApplicationListener<ApplicationReadyEvent> {

    @Resource
    private MapStore store;

    @Resource
    private RestClientFactory restClient;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        try {
            loadVisibleData();
        } catch (Exception e) {
            log.info("[MapInitializer] Failed to load initial data: " + e.getMessage());
        }
    }

    public void loadVisibleData() {
        try {
            loadUsers();
        } catch (Exception e) {
            log.info("[MapInitializer] Failed to load users: " + e.getMessage());
        }

        try {
            loadEvents();
        } catch (Exception e) {
            log.info("[MapInitializer] Failed to load events: " + e.getMessage());
        }
    }

    private void loadUsers() {
        ServiceResponse<List<UserDTO>> response = restClient.getList("/api/core/users", UserDTO.class);
        if (response.isSuccess() && response.getPayload() != null) {
            response.getPayload().forEach(store::updateUser);
        } else {
            log.info("[MapInitializer] User data load failed: " + response.getMessages());
        }
    }

    private void loadEvents() {
        ServiceResponse<List<EventDTO>> response = restClient.getList("/api/core/events", EventDTO.class);
        if (response.isSuccess() && response.getPayload() != null) {
            response.getPayload().forEach(store::updateEvent);
        } else {
            log.info("[MapInitializer] Event data load failed: " + response.getMessages());
        }
    }
}
