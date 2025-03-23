package cz.cvut.fel.infrastructure.request.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor(staticName = "of")
public class ServiceMessage {

    private String code;
    private String message;
    private MessageType type;

}
