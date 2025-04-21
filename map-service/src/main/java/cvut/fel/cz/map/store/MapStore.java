package cvut.fel.cz.map.store;

import cz.cvut.fel.infrastructure.dto.kafka.message.UpdateMessage;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import cz.cvut.fel.infrastructure.kafka.template.SecureKafkaTemplate;
import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MapStore {

    private final Map<Long, UserDTO> visibleUsers = new ConcurrentHashMap<>();
    private final Map<Long, EventDTO> visibleEvents = new ConcurrentHashMap<>();
    @Resource
    private SecureKafkaTemplate secureKafkaTemplate;

    public void updateUser(UserDTO user) {
        boolean visible = "PUBLIC".equals(user.getStatus()) &&
                user.getLatitude() != null && user.getLongitude() != null &&
                (user.getRoles() != null && !user.getRoles().contains("ORGANIZER"));
        if (visible) {
            visibleUsers.put(user.getId(), user);
        } else {
            visibleUsers.remove(user.getId());
        }

        secureKafkaTemplate.send("community-events.map-updates",
                new UpdateMessage("USER", "map/users", Map.of(
                        "user", user,
                        "visible", visible))
        );
    }

    public void updateEvent(EventDTO event) {
        boolean visible = "ONGOING".equals(event.getStatus()) || "CREATED".equals(event.getStatus());
        if (visible) {
            visibleEvents.put(event.getId(), event);
        } else {
            visibleEvents.remove(event.getId());
        }

        // TODO Make it send less data.
        secureKafkaTemplate.send("community-events.map-updates",
                new UpdateMessage("EVENT", "map/events", Map.of(
                        "event", event,
                        "visible", visible)));
    }

    public Collection<UserDTO> getVisibleUsers() {
        return visibleUsers.values();
    }
    public Collection<EventDTO> getVisibleEvents() {
        return visibleEvents.values();
    }

}
