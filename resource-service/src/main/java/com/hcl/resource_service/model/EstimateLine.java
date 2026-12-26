package com.hcl.resource_service.model;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="estimate_lines",indexes=@Index(name="ix_est_project",columnList="project_id"))
public class EstimateLine {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="project_id",nullable=false) public Long projectId;
    @Column(nullable=false,length=160) public String title;
    @Column(nullable=false,length=24) public String category;
    public Long employeeId;
    @Column(nullable=false,precision=10,scale=2) public BigDecimal quantity;
    @Column(nullable=false,precision=12,scale=2) public BigDecimal unitRate;
    protected EstimateLine() {}
    public EstimateLine(Long p,String t,String c,Long e,BigDecimal q,BigDecimal r) { projectId=p;title=t;category=c;employeeId=e;quantity=q;unitRate=r; }
}
