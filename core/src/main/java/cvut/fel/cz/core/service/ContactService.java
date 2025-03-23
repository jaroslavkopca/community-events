package cvut.fel.cz.core.service;

import cz.cvut.fel.infrastructure.dto.model.ContactDTO;
import cz.cvut.fel.infrastructure.dto.model.UserDTO;
import java.util.List;

public interface ContactService {

    ContactDTO addContact(Long userId, Long ContactId);

    List<UserDTO> getContacts(Long userId);

}
