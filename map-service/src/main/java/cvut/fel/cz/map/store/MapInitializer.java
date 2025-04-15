package cvut.fel.cz.map.store;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class MapInitializer implements ApplicationListener<ApplicationReadyEvent> {

    @Resource
    private MapStore store;

    @Resource
    private RestClientFactory restClient;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        loadVisibleData();
    }

//    @Scheduled(fixedRate = 2 * 60 * 1000)
//    public void scheduledRefresh() {
//        loadVisibleData();
//    }

    public void loadVisibleData() {
        loadUsers();
        loadEvents();
    }

    private void loadUsers() {
        ServiceResponse<List<UserDTO>> response = restClient.getList("/api/core/users", UserDTO.class);
        if (response.isSuccess() && response.getPayload() != null) {
            response.getPayload().forEach(store::updateUser);
        }
    }

    private void loadEvents() {
        ServiceResponse<List<EventDTO>> response = restClient.getList("/api/core/events", EventDTO.class);
        if (response.isSuccess() && response.getPayload() != null) {
            response.getPayload().forEach(store::updateEvent);
        }
    }

}
