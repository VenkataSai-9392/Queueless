package com.queueless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.queueless.dto.AppointmentRequest;
import com.queueless.dto.AppointmentResponse;
import com.queueless.entity.Appointment;
import com.queueless.entity.Department;
import com.queueless.entity.Hospital;
import com.queueless.entity.User;
import com.queueless.repository.AppointmentRepository;
import com.queueless.repository.DepartmentRepository;
import com.queueless.repository.UserRepository;
import com.queueless.service.AiWaitTimeService;
import com.queueless.service.AppointmentService;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        appointmentService = new AppointmentService(
                appointmentRepository,
                userRepository,
                departmentRepository,
                new AiWaitTimeService("")
        );
    }

    private Department sampleDepartment() {
        Hospital org = new Hospital();
        org.setId(1L);
        org.setName("Metro National Bank");
        org.setOrganizationType("BANK");

        Department dept = new Department();
        dept.setId(5L);
        dept.setHospital(org);
        dept.setDepartmentName("Account & KYC Desk");
        dept.setAvgServiceMinutes(10);
        dept.setActiveCounters(2);
        dept.setActive(true);
        return dept;
    }

    @Test
    void bookAppointmentAssignsNextTokenAndCalculatesAiWait() {
        User user = new User();
        user.setId(2L);
        Department dept = sampleDepartment();
        LocalDate today = LocalDate.now();

        AppointmentRequest req = new AppointmentRequest();
        req.setUserId(2L);
        req.setDepartmentId(5L);
        req.setAppointmentDate(today);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(departmentRepository.findById(5L)).thenReturn(Optional.of(dept));
        when(appointmentRepository.existsByUser_IdAndDepartment_IdAndAppointmentDateAndStatusIn(
                any(), any(), any(), any())).thenReturn(false);
        when(appointmentRepository.findLastToken(5L, today)).thenReturn(3);
        when(appointmentRepository.countActiveInQueue(5L, today)).thenReturn(3L);
        when(appointmentRepository.countCompletedInQueue(5L, today)).thenReturn(0L);
        when(appointmentRepository.countPeopleAhead(5L, today, 4)).thenReturn(3L);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        AppointmentResponse resp = appointmentService.bookAppointment(req);

        assertEquals(4, resp.getTokenNumber());
        assertEquals("WAITING", resp.getStatus());
        assertEquals("BANK", resp.getOrganizationType());
        assertEquals(3L, resp.getPeopleAhead());
    }

    @Test
    void duplicateActiveBookingIsRejected() {
        User user = new User();
        user.setId(2L);
        Department dept = sampleDepartment();
        LocalDate today = LocalDate.now();

        AppointmentRequest req = new AppointmentRequest();
        req.setUserId(2L);
        req.setDepartmentId(5L);
        req.setAppointmentDate(today);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(departmentRepository.findById(5L)).thenReturn(Optional.of(dept));
        when(appointmentRepository.existsByUser_IdAndDepartment_IdAndAppointmentDateAndStatusIn(
                any(), any(), any(), any())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> appointmentService.bookAppointment(req));
    }

    @Test
    void advanceQueueCompletesCurrentAndStartsNextToken() {
        Department dept = sampleDepartment();
        LocalDate today = LocalDate.now();

        Appointment first = new Appointment();
        first.setDepartment(dept);
        first.setAppointmentDate(today);
        first.setTokenNumber(1);
        first.setStatus("IN_PROGRESS");

        Appointment second = new Appointment();
        second.setDepartment(dept);
        second.setAppointmentDate(today);
        second.setTokenNumber(2);
        second.setStatus("WAITING");

        // Use reflection to assign distinct IDs since id is JPA-generated
        try {
            var idField = Appointment.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(first, 100L);
            idField.set(second, 101L);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }

        when(departmentRepository.findById(5L)).thenReturn(Optional.of(dept));
        when(appointmentRepository.findByDepartment_IdAndAppointmentDateAndStatusInOrderByTokenNumberAsc(
                any(), any(), any())).thenReturn(List.of(first, second));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        AppointmentResponse next = appointmentService.advanceDepartmentQueue(5L, today);

        assertEquals("COMPLETED", first.getStatus());
        assertEquals("IN_PROGRESS", next.getStatus());
        assertEquals(2, next.getTokenNumber());
    }
}
