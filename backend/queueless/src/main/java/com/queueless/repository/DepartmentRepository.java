
package com.queueless.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.queueless.entity.Department;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {

    List<Department> findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(
            Long hospitalId);
}
