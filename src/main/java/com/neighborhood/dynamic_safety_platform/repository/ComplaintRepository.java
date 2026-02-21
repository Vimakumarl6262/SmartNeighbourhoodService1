package com.neighborhood.dynamic_safety_platform.repository;

import com.neighborhood.dynamic_safety_platform.Model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
List<Complaint> findByOfficerAssigned(String email);
}
