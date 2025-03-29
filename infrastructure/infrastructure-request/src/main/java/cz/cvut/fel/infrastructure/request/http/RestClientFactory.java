package cz.cvut.fel.infrastructure.request.http;

import cz.cvut.fel.infrastructure.request.auth.InternalTokenProvider;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import cz.cvut.fel.infrastructure.request.utils.TypeReferenceUtils;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class RestClientFactory implements RestClient {

    @Resource
    private InternalTokenProvider tokenProvider;
    @Resource
    private RestTemplate restTemplate;
    
    private final String gatewayUrl = "http://localhost:8085";

    @Override
    public <T> ServiceResponse<T> get(String url, Class<T> responseClass) {
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        ParameterizedTypeReference<ServiceResponse<T>> type = TypeReferenceUtils.serviceResponseType(responseClass);
        ResponseEntity<ServiceResponse<T>> response = restTemplate.exchange(gatewayUrl + url, HttpMethod.GET, entity, type);
        return injectSender(response);
    }

    @Override
    public <T> ServiceResponse<List<T>> getList(String url, Class<T> elementType) {
        HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
        ParameterizedTypeReference<ServiceResponse<List<T>>> type =
                TypeReferenceUtils.serviceListResponseType(elementType);
        ResponseEntity<ServiceResponse<List<T>>> response =
                restTemplate.exchange(gatewayUrl + url, HttpMethod.GET, entity, type);
        return injectSender(response);
    }

    @Override
    public <T> ServiceResponse<T> post(String url, Object body, Class<T> responseClass) {
        HttpEntity<Object> entity = new HttpEntity<>(body, createHeaders());
        ParameterizedTypeReference<ServiceResponse<T>> type = TypeReferenceUtils.serviceResponseType(responseClass);
        ResponseEntity<ServiceResponse<T>> response = restTemplate.exchange(gatewayUrl + url, HttpMethod.POST, entity, type);
        return injectSender(response);
    }

    @Override
    public <T> ServiceResponse<T> put(String url, Object body, Class<T> responseClass) {
        HttpEntity<Object> entity = new HttpEntity<>(body, createHeaders());
        ParameterizedTypeReference<ServiceResponse<T>> type = TypeReferenceUtils.serviceResponseType(responseClass);
        ResponseEntity<ServiceResponse<T>> response = restTemplate.exchange(gatewayUrl + url, HttpMethod.PUT, entity, type);
        return injectSender(response);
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

    private <T> ServiceResponse<T> injectSender(ResponseEntity<ServiceResponse<T>> response) {
        ServiceResponse<T> body = response.getBody();
        if (body != null) {
            body.setHttpStatus(response.getStatusCodeValue());
            body.setSender(tokenProvider.getClientId());
        }
        return body;
    }

}
