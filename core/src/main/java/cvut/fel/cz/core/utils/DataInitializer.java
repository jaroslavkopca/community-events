package cvut.fel.cz.core.utils;

import cvut.fel.cz.core.mapper.RegisterUserMapper;
import cvut.fel.cz.core.model.Address;
import cvut.fel.cz.core.model.Event;
import cvut.fel.cz.core.model.EventCategory;
import cvut.fel.cz.core.model.Location;
import cvut.fel.cz.core.model.Request;
import cvut.fel.cz.core.model.User;
import cvut.fel.cz.core.model.enums.EventStatus;
import cvut.fel.cz.core.model.enums.EventVisibility;
import cvut.fel.cz.core.model.enums.RequestStatus;
import cvut.fel.cz.core.model.enums.RequestType;
import cvut.fel.cz.core.repository.EventCategoryRepository;
import cvut.fel.cz.core.repository.EventRepository;
import cvut.fel.cz.core.repository.RequestRepository;
import cvut.fel.cz.core.repository.UserRepository;
import cz.cvut.fel.infrastructure.dto.request.RegisterUserRequestDTO;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final EventCategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final RequestRepository requestRepository;

    @Resource
    private RegisterUserMapper registerUserMapper = new RegisterUserMapper();

    @PostConstruct
    public void init() {
        // Create categories
        List<EventCategory> categories = List.of("Party", "Sports", "Hobby", "Social", "Music").stream()
                .map(name -> {
                    EventCategory ec = new EventCategory();
                    ec.setName(name);
                    return ec;
                }).toList();
        categoryRepository.saveAll(categories);

        // Create users
        List<User> users = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            RegisterUserRequestDTO registerUser = new RegisterUserRequestDTO();
            registerUser.setUsername("user" + i);
            registerUser.setPassword("user");
            registerUser.setEmail("user" + i + "@example.com");
            registerUser.setName("User " + i);
            registerUser.setSurname("User" + i);

            User user = registerUserMapper.toEntity(registerUser);
            Location loc = new Location();
            loc.setLatitude(randomInRange(50.0755, 50.095));
            loc.setLongitude(randomInRange(14.4208, 14.450));
            Address address = new Address();
            address.setCity("Prague");
            address.setCountry("Czech Republic");
            loc.setAddress(address);
            user.setLocation(loc);

            users.add(user);
        }
        userRepository.saveAll(users);

        // Create events and assign organizers
        List<Event> events = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            User organizer = users.get(i);
            organizer.setOrganizing(true);

            Event event = new Event();
            event.setTitle("Event " + (i + 1));
            event.setDescription("Pes pes pes");
            event.setEventCategory(categories.get(i % categories.size()));
            event.setEventStatus(randomEnum(EventStatus.class));
            event.setEventVisibility(i % 2 == 0 ? EventVisibility.PUBLIC : EventVisibility.PRIVATE);
            event.setOrganizer(organizer);
            event.setParticipants(new ArrayList<>());
            event.setRequests(new ArrayList<>());

            Location loc = new Location();
            loc.setLatitude(randomInRange(50.08, 50.09));
            loc.setLongitude(randomInRange(14.42, 14.44));
            Address address = new Address();
            address.setCity("Prague");
            address.setStreet("Street " + i);
            address.setCountry("Czech Republic");
            loc.setAddress(address);
            event.setLocation(loc);
            event.setEventStatus(EventStatus.ONGOING);

            organizer.setOrganizedEvent(event);
            events.add(event);
        }

        eventRepository.saveAll(events);

        // Add participants and requests
        for (Event event : events) {
            List<User> possibleParticipants = users.subList(10, 25);
            Collections.shuffle(possibleParticipants);

            for (int j = 0; j < 5; j++) {
                User participant = possibleParticipants.get(j);
                event.getParticipants().add(participant);

                Request request = new Request();
                request.setRequester(participant);
                request.setRecipient(event.getOrganizer());
                request.setType(RequestType.APPLICATION);
                request.setStatus(randomEnum(RequestStatus.class));
                request.setEvent(event);

                requestRepository.save(request);
            }
        }

        userRepository.saveAll(users);
        eventRepository.saveAll(events);
    }

    private <T extends Enum<?>> T randomEnum(Class<T> clazz) {
        int x = new Random().nextInt(clazz.getEnumConstants().length);
        return clazz.getEnumConstants()[x];
    }

    private double randomInRange(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }
}
