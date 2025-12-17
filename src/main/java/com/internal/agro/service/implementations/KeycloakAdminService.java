package com.internal.agro.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class KeycloakAdminService {

    @Value("${keycloak.auth-server-url}")
    private String keycloakUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.resource}")
    private String clientId;

    @Value("${keycloak.credentials.secret}")
    private String clientSecret;

    private final RestTemplate restTemplate = new RestTemplate();

    private String getAdminToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("grant_type", "client_credentials");

        Map<String, String> response = restTemplate.postForObject(
                keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token",
                form,
                Map.class
        );

        return response.get("access_token");
    }

    public void addRoleToUser(String keycloakUserId, String roleName) {
        String token = getAdminToken();

        Map<String, Object> role = restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/roles/" + roleName,
                HttpMethod.GET,
                new HttpEntity<>(createHeaders(token)),
                Map.class
        ).getBody();

        restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + keycloakUserId + "/role-mappings/realm",
                HttpMethod.POST,
                new HttpEntity<>(List.of(role), createHeaders(token)),
                Void.class
        );
    }

    private HttpHeaders createHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    public boolean checkOldPassword(String username, String oldPassword) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("grant_type", "password");
        form.add("username", username);
        form.add("password", oldPassword);

        try {
            restTemplate.postForObject(
                    keycloakUrl + "/realms/" + realm + "/protocol/openid-connect/token",
                    form,
                    Map.class
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void changePassword(String keycloakUserId, String newPassword) {
        String token = getAdminToken();

        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "password");
        payload.put("temporary", false);
        payload.put("value", newPassword);

        HttpEntity<?> request = new HttpEntity<>(payload, createHeaders(token));

        restTemplate.exchange(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + keycloakUserId + "/reset-password",
                HttpMethod.PUT,
                request,
                Void.class
        );
    }
}

