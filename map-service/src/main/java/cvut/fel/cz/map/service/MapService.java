package cvut.fel.cz.map.service;

import cvut.fel.cz.map.store.MapStore;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Provide location-based filtering for visible users and events.
 *
 * <p>This service uses the Haversine formula to compute distances and filter
 * users or events within a specified radius from a given point.</p>
 */
@Service
public class MapService {

    @Resource
    private MapStore mapStore;

    public List<UserDTO> getNearbyUsers(double lat, double lng, double radiusKm) {
        return mapStore.getVisibleUsers().stream()
                .filter(user -> haversine(lat, lng, user.getLatitude(), user.getLongitude()) <= radiusKm)
                .toList();
    }
    public List<EventDTO> getNearbyEvents(double lat, double lng, double radiusKm) {
        return mapStore.getVisibleEvents().stream()
                .filter(event -> haversine(lat, lng, event.getLatitude(), event.getLongitude()) <= radiusKm)
                .toList();
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

}
