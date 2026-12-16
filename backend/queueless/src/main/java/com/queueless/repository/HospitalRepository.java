package com.queueless.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.queueless.entity.Hospital;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {

    List<Hospital> findByActiveTrueOrderByNameAsc();

    List<Hospital> findByOrganizationTypeIgnoreCaseAndActiveTrueOrderByNameAsc(String organizationType);

    List<Hospital> findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(String name);

    Optional<Hospital> findByNameIgnoreCase(String name);
}
