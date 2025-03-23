package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.model.Contact;
import cz.cvut.fel.infrastructure.dto.model.ContactDTO;
import java.util.List;

public class ContactMapper extends GenericMapper<Contact, ContactDTO> {

    public ContactDTO toDTO(Contact contact) {
        return super.toDTO(contact, ContactDTO.class);
    }

    public Contact toEntity(ContactDTO dto) {
        return super.toEntity(dto, Contact.class);
    }

    public List<ContactDTO> toDTOList(List<Contact> contactList) {
        return super.toDTOList(contactList, ContactDTO.class);
    }

    public List<Contact> toEntityList(List<ContactDTO> dtoList) {
        return super.toEntityList(dtoList, Contact.class);
    }

}
