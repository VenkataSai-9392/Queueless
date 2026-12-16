package com.queueless.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.queueless.entity.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
        SELECT COALESCE(MAX(a.tokenNumber), 0)
        FROM Appointment a
        WHERE a.department.id = :departmentId
          AND a.appointmentDate = :appointmentDate
    """)
    Integer findLastToken(
            @Param("departmentId") Long departmentId,
            @Param("appointmentDate") LocalDate appointmentDate
    );

    @Query("""
        SELECT COUNT(a)
        FROM Appointment a
        WHERE a.department.id = :departmentId
          AND a.appointmentDate = :appointmentDate
          AND a.status IN ('WAITING', 'IN_PROGRESS')
    """)
    long countActiveInQueue(
            @Param("departmentId") Long departmentId,
            @Param("appointmentDate") LocalDate appointmentDate
    );

    @Query("""
        SELECT COUNT(a)
        FROM Appointment a
        WHERE a.department.id = :departmentId
          AND a.appointmentDate = :appointmentDate
          AND a.status IN ('WAITING', 'IN_PROGRESS')
          AND a.tokenNumber < :tokenNumber
    """)
    long countPeopleAhead(
            @Param("departmentId") Long departmentId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("tokenNumber") Integer tokenNumber
    );

    @Query("""
        SELECT COALESCE(MIN(a.tokenNumber), 0)
        FROM Appointment a
        WHERE a.department.id = :departmentId
          AND a.appointmentDate = :appointmentDate
          AND a.status = 'IN_PROGRESS'
    """)
    Integer findInProgressToken(
            @Param("departmentId") Long departmentId,
            @Param("appointmentDate") LocalDate appointmentDate
    );

    @Query("""
        SELECT COALESCE(MAX(a.tokenNumber), 0)
        FROM Appointment a
        WHERE a.department.id = :departmentId
          AND a.appointmentDate = :appointmentDate
          AND a.status = 'COMPLETED'
    """)
    Integer findLastCompletedToken(
            @Param("departmentId") Long departmentId,
            @Param("appointmentDate") LocalDate appointmentDate
    );

    @Query("""
        SELECT COUNT(a)
        FROM Appointment a
        WHERE a.department.id = :departmentId
          AND a.appointmentDate = :appointmentDate
          AND a.status = 'COMPLETED'
    """)
    long countCompletedInQueue(
            @Param("departmentId") Long departmentId,
            @Param("appointmentDate") LocalDate appointmentDate
    );

    @Query("""
        SELECT COUNT(a)
        FROM Appointment a
        WHERE a.department.hospital.id = :hospitalId
          AND a.appointmentDate = :appointmentDate
          AND a.status IN ('WAITING', 'IN_PROGRESS')
    """)
    long countActiveByHospitalAndDate(
            @Param("hospitalId") Long hospitalId,
            @Param("appointmentDate") LocalDate appointmentDate
    );

    List<Appointment> findByDepartment_IdAndAppointmentDateAndStatusInOrderByTokenNumberAsc(
            Long departmentId,
            LocalDate appointmentDate,
            Collection<String> statuses
    );

    boolean existsByUser_IdAndDepartment_IdAndAppointmentDateAndStatusIn(
            Long userId,
            Long departmentId,
            LocalDate appointmentDate,
            Collection<String> statuses
    );

    List<Appointment> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
