package cz.cvut.fel.infrastructure.request.auth;

import jakarta.annotation.Resource;
import java.time.Instant;
import java.util.Map;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

/**
 * Fetche and cache internal access tokens for inter-service communication
 * using the client_credentials grant type.
 */
@Component
@Slf4j
public class InternalTokenProvider {

    @Resource
    private RestTemplate restTemplate;

    @Getter
    @Value("${internal.auth.client-id}")
    private String clientId;

    @Value("${internal.auth.client-secret}")
    private String clientSecret;

    @Value("${internal.auth.token-uri}")
    private String tokenUri;

    private String cachedToken;
    private Instant expiresAt;

    /**
     * Return a cached token or fetch a new one if expired.
     *
     * @return bearer token as String
     */
    public synchronized String getAccessToken() {
        if (cachedToken == null || Instant.now().isAfter(expiresAt)) {
            refreshToken();
        }
        return cachedToken;
    }

    /**
     * Fetch a fresh access token from the Auth Server using client credentials.
     */
    private void refreshToken() {
        log.info("Fetching new internal token for clientId={}", clientId);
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
            log.info("Token acquired, expires in {}s", expiresIn);
        } else {
            log.error("Failed to fetch token: {}", response);
            throw new IllegalStateException("Failed to fetch access token from " + tokenUri);
        }
    }

}
