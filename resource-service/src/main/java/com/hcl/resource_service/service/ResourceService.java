package com.hcl.resource_service.service;
import com.hcl.resource_service.dto.ResourceDtos.*;
import com.hcl.resource_service.model.*;
import java.math.BigDecimal;
import java.util.List;
public interface ResourceService {
    Summary summary(Long project,String token);
    Summary budget(Long project,BudgetInput input,String token);
    EstimateLine estimate(Long project,EstimateInput input,String token);
    void deleteEstimate(Long project,Long id,String token);
    Expense expense(Long project,ExpenseInput input,String token);
    Expense review(Long project,Long id,ReviewInput input,String token);
    List<Suggestion> suggestions(Long project,String skill,BigDecimal hours,String token);
}
