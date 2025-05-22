package cvut.fel.cz.core.integration;

import static org.assertj.core.api.Assertions.assertThat;

import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserControllerIntegrationTest extends BaseIntegrationTest {

    @BeforeEach
    void setup() {
        useTokenForTestUser();
    }

    @Test
    void shouldGetAllUsers() {
        ServiceResponse<?> response = restClient.get("/users", Object.class);
        assertThat(response.getHttpStatus()).isEqualTo(200);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldGetUserById() {
        ServiceResponse<?> response = restClient.get("/users/1", Object.class);
        assertThat(response.getHttpStatus()).isEqualTo(200);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldReturnRolesForUser() {
        ServiceResponse<?> response = restClient.get("/users/roles?userId=1", Object.class);
        assertThat(response.getHttpStatus()).isEqualTo(200);
        assertThat(response.isSuccess()).isTrue();
    }
}
