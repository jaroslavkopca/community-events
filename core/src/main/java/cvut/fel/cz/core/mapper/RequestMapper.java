package cvut.fel.cz.core.mapper;

import cvut.fel.cz.core.model.Request;
import cz.cvut.fel.infrastructure.dto.model.RequestDTO;
import java.util.List;

public class RequestMapper extends GenericMapper<Request, RequestDTO>{

    public RequestDTO toDTO(Request request) {
        return super.toDTO(request, RequestDTO.class);
    }

    public Request toEntity(RequestDTO dto) {
        return super.toEntity(dto, Request.class);
    }

    public List<RequestDTO> toDTOList(List<Request> requestList) {
        return super.toDTOList(requestList, RequestDTO.class);
    }

    public List<Request> toEntityList(List<RequestDTO> dtoList) {
        return super.toEntityList(dtoList, Request.class);
    }

}
