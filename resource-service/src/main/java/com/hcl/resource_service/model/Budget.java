package com.hcl.resource_service.model;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="project_budgets")
public class Budget {
    @Id public Long projectId;
    @Column(nullable=false,precision=16,scale=2) public BigDecimal allocated;
    @Version public Long version;
    protected Budget() {}
    public Budget(Long projectId,BigDecimal allocated) { this.projectId=projectId; this.allocated=allocated; }
}
