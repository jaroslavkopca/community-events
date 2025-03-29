package cvut.fel.cz.core.service.request;

import cz.cvut.fel.infrastructure.dto.kafka.commands.JoinValidateCommand;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestDTO;
import cz.cvut.fel.infrastructure.dto.request.JoinEventRequestValidatedDTO;
import jakarta.annotation.Resource;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class JoinEventRequestServiceImpl implements JoinEventRequestService {

    @Resource
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void publishJoinRequest(JoinEventRequestDTO request) {
        JoinValidateCommand command = new JoinValidateCommand(
                request.getUserId(),
                request.getEventId()
        );

        kafkaTemplate.send("join-validate-command", command);
    }

    @Override
    public JoinEventRequestValidatedDTO validate(JoinEventRequestDTO request) {
        // TODO VALIDATION
        JoinEventRequestValidatedDTO joinEventRequestValidated = new JoinEventRequestValidatedDTO();
        joinEventRequestValidated.setValidated(true);
        joinEventRequestValidated.setEventId(request.getEventId());
        joinEventRequestValidated.setUserId(request.getUserId());
        return joinEventRequestValidated;
    }

}
