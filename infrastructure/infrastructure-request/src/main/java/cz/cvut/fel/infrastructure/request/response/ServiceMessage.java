package cz.cvut.fel.infrastructure.request.response;

import cz.cvut.fel.infrastructure.request.resolver.MessageResolver;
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

    public static ServiceMessage of(String code, MessageType type, Object... args) {
        String localized = MessageResolver.resolve(code, args);
        return new ServiceMessage(code, localized, type);
    }

    public void setCode(String code) {
        setCode(code, (Object) null);
    }

    public void setCode(String code,  Object... args) {
        this.code = code;
        this.message = MessageResolver.resolve(code, args);
    }

}
