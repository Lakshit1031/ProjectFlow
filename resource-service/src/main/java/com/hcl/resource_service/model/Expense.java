package com.hcl.resource_service.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="expense_requests",indexes=@Index(name="ix_exp_project",columnList="project_id"))
public class Expense {
    public enum Status { PENDING, APPROVED, REJECTED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="project_id",nullable=false) public Long projectId;
    @Column(nullable=false) public Long employeeId;
    @Column(nullable=false,length=160) public String title;
    @Column(nullable=false,length=24) public String category;
    @Column(nullable=false,precision=16,scale=2) public BigDecimal amount;
    @Column(nullable=false,length=2000) public String justification;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) public Status status=Status.PENDING;
    @Column(nullable=false) public Instant submittedAt=Instant.now();
    public Instant reviewedAt;
    public Long reviewedBy;
    @Column(length=2000) public String reviewNote;
    @Version public Long version;
    protected Expense() {}
    public Expense(Long p,Long e,String t,String c,BigDecimal a,String j) {projectId=p;employeeId=e;title=t;category=c;amount=a;justification=j;}
}
