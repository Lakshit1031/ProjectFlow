package com.hcl.resource_service.repository;
import com.hcl.resource_service.model.EstimateLine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EstimateRepository extends JpaRepository<EstimateLine,Long> {
    List<EstimateLine> findByProjectIdOrderByIdDesc(Long id);
}
