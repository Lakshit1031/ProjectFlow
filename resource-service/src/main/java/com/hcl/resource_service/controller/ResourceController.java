package com.hcl.resource_service.controller;
import com.hcl.resource_service.dto.ResourceDtos.*;
import com.hcl.resource_service.model.*;
import com.hcl.resource_service.service.ResourceService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/resources/projects/{projectId}")
public class ResourceController {
    private final ResourceService service;
    public ResourceController(ResourceService service){this.service=service;}
    @GetMapping public Summary summary(@PathVariable Long projectId,@AuthenticationPrincipal Jwt jwt){return service.summary(projectId,jwt.getTokenValue());}
    @PutMapping("/budget") public Summary budget(@PathVariable Long projectId,@Valid @RequestBody BudgetInput input,@AuthenticationPrincipal Jwt jwt){return service.budget(projectId,input,jwt.getTokenValue());}
    @PostMapping("/estimates") @ResponseStatus(HttpStatus.CREATED)
    public EstimateLine estimate(@PathVariable Long projectId,@Valid @RequestBody EstimateInput input,@AuthenticationPrincipal Jwt jwt){return service.estimate(projectId,input,jwt.getTokenValue());}
    @DeleteMapping("/estimates/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEstimate(@PathVariable Long projectId,@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){service.deleteEstimate(projectId,id,jwt.getTokenValue());}
    @PostMapping("/expenses") @ResponseStatus(HttpStatus.CREATED)
    public Expense expense(@PathVariable Long projectId,@Valid @RequestBody ExpenseInput input,@AuthenticationPrincipal Jwt jwt){return service.expense(projectId,input,jwt.getTokenValue());}
    @PatchMapping("/expenses/{id}") public Expense review(@PathVariable Long projectId,@PathVariable Long id,@Valid @RequestBody ReviewInput input,@AuthenticationPrincipal Jwt jwt){return service.review(projectId,id,input,jwt.getTokenValue());}
    @GetMapping("/suggestions") public List<Suggestion> suggestions(@PathVariable Long projectId,@RequestParam(defaultValue="") String skill,@RequestParam(defaultValue="40") BigDecimal hours,@AuthenticationPrincipal Jwt jwt){return service.suggestions(projectId,skill,hours,jwt.getTokenValue());}
}
