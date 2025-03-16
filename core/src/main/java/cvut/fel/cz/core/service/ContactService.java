package cvut.fel.cz.core.service;

import cvut.fel.cz.core.DTO.ContactDTO;
import cvut.fel.cz.core.DTO.UserDTO;
import java.util.List;

public interface ContactService {

    ContactDTO addContact(Long userId, Long ContactId);

    List<UserDTO> getContacts(Long userId);

}
