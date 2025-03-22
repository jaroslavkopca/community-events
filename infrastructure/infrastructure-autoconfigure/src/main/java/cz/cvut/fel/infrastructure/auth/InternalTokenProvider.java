package cz.cvut.fel.infrastructure.auth;

import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Component
public class InternalTokenProvider {

    private final RestTemplate restTemplate;

    @Value("${internal.auth.client-id}")
    private String clientId;

    @Value("${internal.auth.client-secret}")
    private String clientSecret;

    @Value("${internal.auth.token-uri}")
    private String tokenUri;

    private String cachedToken;
    private Instant expiresAt;

    public InternalTokenProvider(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public synchronized String getAccessToken() {
        if (cachedToken == null || Instant.now().isAfter(expiresAt)) {
            refreshToken();
        }
        return cachedToken;
    }

    private void refreshToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(clientId, clientSecret);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("scope", "internal");

        HttpEntity<?> entity = new HttpEntity<>(form, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(tokenUri, entity, Map.class);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            this.cachedToken = (String) response.getBody().get("access_token");
            int expiresIn = (int) response.getBody().getOrDefault("expires_in", 300);
            this.expiresAt = Instant.now().plusSeconds(expiresIn - 10);
        } else {
            throw new IllegalStateException("Failed to fetch access token from " + tokenUri);
        }
    }

}
