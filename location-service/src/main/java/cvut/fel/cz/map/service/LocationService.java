package cvut.fel.cz.map.service;

import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LocationService {

    public double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public List<EventDTO> getNearbyEvents(List<EventDTO> allEvents, double lat, double lng, double radiusKm) {
        return allEvents.stream().filter(event -> {
            if (event.getLatitude() == null || event.getLongitude() == null)
                return false;
            double distance = haversine(lat, lng, event.getLatitude(), event.getLongitude());
            return distance <= radiusKm;
        }).toList();
    }

}
