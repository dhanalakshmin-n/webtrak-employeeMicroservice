package com.webtrak.employee.client;

import com.webtrak.employee.client.dto.AdminAllocationDto;
import com.webtrak.employee.client.dto.AdminProjectDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;

/**
 * Client for admin-service. Uses caller's JWT for authorization.
 * MANAGER can get projects they manage and allocations for those projects.
 */
@Component
public class AdminServiceClient {

    private final WebClient webClient;

    public AdminServiceClient(
            WebClient.Builder builder,
            @Value("${admin-service.base-url:http://localhost:8083}") String baseUrl
    ) {
        this.webClient = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * GET /api/projects/managed-by-me. Requires MANAGER role; use caller's Bearer token.
     */
    public List<AdminProjectDto> getProjectsManagedByMe(String bearerToken) {
        if (bearerToken == null || bearerToken.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return webClient.get()
                    .uri("/api/projects/managed-by-me")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<AdminProjectDto>>() {})
                    .block();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * GET /api/allocations/user/{userId}. Use caller's Bearer token. EMPLOYEE can only get own (userId == caller).
     */
    public List<AdminAllocationDto> getAllocationsByUser(Long userId, String bearerToken) {
        if (userId == null || bearerToken == null || bearerToken.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return webClient.get()
                    .uri("/api/allocations/user/{userId}", userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<AdminAllocationDto>>() {})
                    .block();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * GET /api/allocations/project/{projectId}. Use caller's Bearer token.
     */
    public List<AdminAllocationDto> getAllocationsByProject(Long projectId, String bearerToken) {
        if (projectId == null || bearerToken == null || bearerToken.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return webClient.get()
                    .uri("/api/allocations/project/{projectId}", projectId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<AdminAllocationDto>>() {})
                    .block();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
