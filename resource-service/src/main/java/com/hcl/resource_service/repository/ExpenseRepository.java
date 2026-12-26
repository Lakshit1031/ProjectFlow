package com.hcl.resource_service.repository;
import com.hcl.resource_service.model.Expense;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
public interface ExpenseRepository extends JpaRepository<Expense,Long> {
    List<Expense> findByProjectIdOrderByIdDesc(Long id);
    List<Expense> findByProjectIdAndEmployeeIdOrderByIdDesc(Long id,Long employeeId);
    @Query("select coalesce(sum(e.amount),0) from Expense e where e.projectId=:id and e.status=:status")
    BigDecimal total(@Param("id") Long id,@Param("status") Expense.Status status);
}
