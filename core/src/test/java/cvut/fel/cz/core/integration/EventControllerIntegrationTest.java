package cvut.fel.cz.core.integration;

import static org.assertj.core.api.Assertions.assertThat;

import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EventControllerIntegrationTest extends BaseIntegrationTest {

    @BeforeEach
    void setup() {
        useTokenForTestUser();
    }

    @Test
    void shouldGetAllEvents() {
        ServiceResponse<?> response = restClient.get("/events", Object.class);

        assertThat(response).isNotNull();
        assertThat(response.getHttpStatus()).isEqualTo(200);
        assertThat(response.isSuccess()).isTrue();
    }

}
