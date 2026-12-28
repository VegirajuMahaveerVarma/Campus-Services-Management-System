package com.campus.repository;

import com.campus.entity.StudentServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentServiceRequestRepository extends JpaRepository<StudentServiceRequest, Long> {
    List<StudentServiceRequest> findByUserEmailOrderByCreatedAtDesc(String email);

    List<StudentServiceRequest> findAllByOrderByCreatedAtDesc();
}
