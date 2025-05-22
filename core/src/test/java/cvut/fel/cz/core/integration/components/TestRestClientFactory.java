package cvut.fel.cz.core.integration.components;

import cz.cvut.fel.infrastructure.request.http.RestClientFactory;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import cz.cvut.fel.infrastructure.request.utils.TypeReferenceUtils;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Primary
@Profile("test")
@Component
public class TestRestClientFactory extends RestClientFactory {

    @Resource
    private TestInternalTokenProvider tokenProvider;

    private final RestTemplate restTemplate = new RestTemplate();

    @Setter
    private int port;

    private String localBaseUrl() {
        return "http://localhost:" + port;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(tokenProvider.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private <T> HttpEntity<T> createEntity(T body) {
        return new HttpEntity<>(body, createHeaders());
    }

    private <T> ServiceResponse<T> exchange(String url, HttpMethod method, Object body, ParameterizedTypeReference<ServiceResponse<T>> type) {
        String fullUrl = localBaseUrl() + url;
        HttpEntity<?> entity = (body != null) ? createEntity(body) : new HttpEntity<>(createHeaders());
        ResponseEntity<ServiceResponse<T>> response = restTemplate.exchange(fullUrl, method, entity, type);

        ServiceResponse<T> result = response.getBody();
        if (result != null) {
            result.setHttpStatus(response.getStatusCode().value());
            result.setSource("test-client");
        }
        return result;
    }

    @Override
    public <T> ServiceResponse<T> get(String url, Class<T> responseClass) {
        return exchange(url, HttpMethod.GET, null, TypeReferenceUtils.serviceResponseType(responseClass));
    }

    @Override
    public <T> ServiceResponse<List<T>> getList(String url, Class<T> elementType) {
        return exchange(url, HttpMethod.GET, null, TypeReferenceUtils.serviceListResponseType(elementType));
    }

    @Override
    public <T> ServiceResponse<T> post(String url, Object body, Class<T> responseClass) {
        return exchange(url, HttpMethod.POST, body, TypeReferenceUtils.serviceResponseType(responseClass));
    }

    @Override
    public <T> ServiceResponse<T> put(String url, Object body, Class<T> responseClass) {
        return exchange(url, HttpMethod.PUT, body, TypeReferenceUtils.serviceResponseType(responseClass));
    }

    @Override
    public <T> ServiceResponse<T> patch(String url, Object body, Class<T> responseClass) {
        return exchange(url, HttpMethod.PATCH, body, TypeReferenceUtils.serviceResponseType(responseClass));
    }

    @Override
    public void delete(String url) {
        String fullUrl = localBaseUrl() + url;
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        restTemplate.exchange(fullUrl, HttpMethod.DELETE, entity, Void.class);
    }
}
