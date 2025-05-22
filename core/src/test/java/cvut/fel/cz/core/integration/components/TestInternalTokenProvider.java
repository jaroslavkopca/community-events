package cvut.fel.cz.core.integration.components;

import cz.cvut.fel.infrastructure.request.auth.InternalTokenProvider;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Primary
@Profile("test")
public class TestInternalTokenProvider extends InternalTokenProvider {

    private String token = "test-internal-token";

    public void setToken(String token) {
        this.token = token;
    }

    @Override
    public synchronized String getAccessToken() {
        return token;
    }

    @Override
    public String getClientId() {
        return "test-client";
    }
}
