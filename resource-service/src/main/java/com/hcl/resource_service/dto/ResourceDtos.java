package com.hcl.resource_service.dto;
import com.hcl.resource_service.model.Expense;
import com.hcl.resource_service.model.EstimateLine;
import com.hcl.resource_service.client.WorkspaceClient.Skill;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
public final class ResourceDtos {
    public enum Category { LABOR, SOFTWARE, EQUIPMENT, TRAVEL, OTHER }
    public record BudgetInput(@NotNull @DecimalMin("0.01") @Digits(integer=12,fraction=2) BigDecimal amount) {}
    public record EstimateInput(@NotBlank @Size(max=160) String title,@NotNull Category category,
        @Positive Long employeeId,@NotNull @DecimalMin("0.01") @Digits(integer=6,fraction=2) BigDecimal quantity,
        @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal unitRate) {}
    public record ExpenseInput(@NotBlank @Size(max=160) String title,@NotNull Category category,
        @NotNull @DecimalMin("0.01") @Digits(integer=12,fraction=2) BigDecimal amount,
        @NotBlank @Size(max=2000) String justification) {}
    public record ReviewInput(@NotNull Expense.Status status,@Size(max=2000) String note) {}
    public record Summary(boolean configured,BigDecimal allocated,BigDecimal approved,BigDecimal remaining,
        BigDecimal pending,BigDecimal estimated,List<EstimateLine> estimates,List<Expense> expenses) {}
    public record Suggestion(Long id,String email,BigDecimal hourlyRate,BigDecimal weeklyCapacityHours,
        List<Skill> skills,int matchLevel,BigDecimal estimatedCost,boolean withinWeeklyCapacity) {}
}
