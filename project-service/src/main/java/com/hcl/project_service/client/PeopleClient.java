package com.hcl.project_service.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Component
public class PeopleClient {
    public record Account(Long id, String email, String role, boolean enabled) {}

    private final RestClient client;

    public PeopleClient(@LoadBalanced RestClient.Builder builder) {
        client = builder.baseUrl("http://people-service").build();
    }

    public Account current(String token) {
        Account account = get("/api/v1/users/me", token, Account.class);
        if (!account.enabled() || account.id() == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "Account unavailable");
        }
        return account;
    }

    // Only admins can call the existing People Service directory endpoint.
    public void requireManager(Long id, String token) {
        for (Account account : get("/api/v1/users", token, Account[].class)) {
            if (account.enabled() && id.equals(account.id())
                    && "ROLE_MANAGER".equals(account.role())) return;
        }
        throw new ResponseStatusException(BAD_REQUEST, "Select an active manager");
    }

    public boolean eligible(Long userId, String token) {
        return get("/internal/employees/" + userId + "/eligible", token, Boolean.class);
    }

    private <T> T get(String path, String token, Class<T> type) {
        try {
            T result = client.get().uri(path)
                    .headers(h -> h.setBearerAuth(token)).retrieve().body(type);
            if (result == null) throw new ResponseStatusException(BAD_GATEWAY);
            return result;
        } catch (RestClientResponseException e) {
            int code = e.getStatusCode().value();
            if (code == 401 || code == 403) {
                throw new ResponseStatusException(e.getStatusCode(), "Account access denied");
            }
            throw new ResponseStatusException(BAD_GATEWAY, "People lookup failed");
        } catch (RestClientException e) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "People Service unavailable");
        }
    }
}
