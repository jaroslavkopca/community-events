package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.model.Request;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class RequestMapper extends GenericMapper<Request, RequestDTO>{

    public RequestDTO toDTO(Request request) {
        if (request == null) return null;

        RequestDTO dto = new RequestDTO();
        dto.setId(request.getId());
        dto.setType(request.getType().name());
        dto.setStatus(request.getStatus().name());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setRespondedAt(request.getRespondedAt());

        dto.setRequesterId(request.getRequester().getId());
        dto.setRequesterName(request.getRequester().getUsername());

        dto.setRecipientId(request.getRecipient().getId());
        dto.setRecipientName(request.getRecipient().getUsername());

        dto.setEventId(request.getEvent().getId());
        dto.setEventTitle(request.getEvent().getTitle());

        return dto;
    }

    public Request toEntity(RequestDTO dto) {
        return super.toEntity(dto, Request.class);
    }

    public List<RequestDTO> toDTOList(List<Request> requestList) {
        return requestList.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<Request> toEntityList(List<RequestDTO> dtoList) {
        return super.toEntityList(dtoList, Request.class);
    }

}
