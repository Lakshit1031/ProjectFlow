package com.hcl.resource_service.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Component
public class WorkspaceClient {
    public record Account(Long id, String email, String role, boolean enabled) {}
    public record Project(Long id, String name, Long managerId, LocalDate startDate, LocalDate endDate, String status) {}
    public record Skill(String name, int level) {}
    public record Candidate(Long id, String email, BigDecimal hourlyRate, BigDecimal weeklyCapacityHours, List<Skill> skills) {}
    public record Access(Account account, Project project) {
        public boolean owner() { return "ROLE_MANAGER".equals(account.role()) && project.managerId().equals(account.id()); }
        public boolean admin() { return "ROLE_ADMIN".equals(account.role()); }
        public boolean employee() { return "ROLE_EMPLOYEE".equals(account.role()); }
    }
    private final RestClient client;
    public WorkspaceClient(@LoadBalanced RestClient.Builder builder) { client=builder.build(); }
    public Access access(Long projectId,String token) {
        Account account=get("people-service","/api/v1/users/me",token,Account.class);
        if (!account.enabled() || account.id()==null) throw new ResponseStatusException(UNAUTHORIZED,"Account unavailable");
        Project project=Arrays.stream(get("project-service","/api/v1/projects",token,Project[].class))
            .filter(p->projectId.equals(p.id())).findFirst()
            .orElseThrow(()->new ResponseStatusException(FORBIDDEN,"Project access denied"));
        return new Access(account,project);
    }
    public List<Candidate> candidates(String token) {
        return Arrays.asList(get("people-service","/internal/employees/candidates",token,Candidate[].class));
    }
    private <T> T get(String service,String path,String token,Class<T> type) {
        try {
            T result=client.get().uri("http://"+service+path).headers(h->h.setBearerAuth(token)).retrieve().body(type);
            if(result==null) throw new ResponseStatusException(BAD_GATEWAY,"Empty service response");
            return result;
        } catch(RestClientResponseException e) {
            if(e.getStatusCode().value()==401 || e.getStatusCode().value()==403)
                throw new ResponseStatusException(e.getStatusCode(),"Account access denied");
            throw new ResponseStatusException(BAD_GATEWAY,"Workspace lookup failed");
        } catch(RestClientException e) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE,"Workspace service unavailable");
        }
    }
}
