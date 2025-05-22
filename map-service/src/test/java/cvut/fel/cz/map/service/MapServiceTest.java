package cvut.fel.cz.map.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import cvut.fel.cz.map.store.MapStore;
import cz.cvut.fel.infrastructure.dto.model.EventDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class MapServiceTest {

    @Mock
    private MapStore mapStore;

    @InjectMocks
    private MapService mapService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getNearbyUsers_shouldReturnOnlyUsersWithinRadius() {
        UserDTO userNearby = new UserDTO();
        userNearby.setLatitude(50.087); // Prague
        userNearby.setLongitude(14.421);

        UserDTO userFar = new UserDTO();
        userFar.setLatitude(48.8566); // Paris
        userFar.setLongitude(2.3522);

        when(mapStore.getVisibleUsers()).thenReturn(List.of(userNearby, userFar));

        List<UserDTO> result = mapService.getNearbyUsers(50.087, 14.421, 100.0);

        assertThat(result).containsExactly(userNearby);
    }

    @Test
    void getNearbyEvents_shouldReturnOnlyEventsWithinRadius() {
        EventDTO eventNearby = new EventDTO();
        eventNearby.setLatitude(50.087); // Prague
        eventNearby.setLongitude(14.421);

        EventDTO eventFar = new EventDTO();
        eventFar.setLatitude(48.8566); // Paris
        eventFar.setLongitude(2.3522);

        when(mapStore.getVisibleEvents()).thenReturn(List.of(eventNearby, eventFar));

        List<EventDTO> result = mapService.getNearbyEvents(50.087, 14.421, 100.0);

        assertThat(result).containsExactly(eventNearby);
    }

}
