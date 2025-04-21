package cz.cvut.fel.infrastructure.request.http;

import cz.cvut.fel.infrastructure.request.auth.InternalTokenProvider;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import cz.cvut.fel.infrastructure.request.utils.TypeReferenceUtils;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class RestClientFactory implements RestClient {

    @Resource
    private InternalTokenProvider tokenProvider;

    @Resource
    private RestTemplate restTemplate;

    private final String gatewayUrl = "http://localhost:8085"; // 🔁 move to config later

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
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        restTemplate.exchange(gatewayUrl + url, HttpMethod.DELETE, entity, Void.class);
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
        HttpEntity<?> entity = (body != null) ? createEntity(body) : new HttpEntity<>(createHeaders());
        ResponseEntity<ServiceResponse<T>> response = restTemplate.exchange(
                gatewayUrl + url,
                method,
                entity,
                type
        );
        return enrich(response);
    }

    private <T> ServiceResponse<T> enrich(ResponseEntity<ServiceResponse<T>> response) {
        ServiceResponse<T> result = response.getBody();
        if (result != null) {
            result.setHttpStatus(response.getStatusCode().value());
            result.setSource(tokenProvider.getClientId());
        }
        return result;
    }

}
