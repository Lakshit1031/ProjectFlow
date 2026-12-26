package com.hcl.resource_service.repository;
import com.hcl.resource_service.model.Budget;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface BudgetRepository extends JpaRepository<Budget,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Budget b where b.projectId=:id")
    Optional<Budget> lock(@Param("id") Long id);
}
