package com.queueless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.queueless.dto.OrganizationResponse;
import com.queueless.entity.Hospital;
import com.queueless.repository.AppointmentRepository;
import com.queueless.repository.DepartmentRepository;
import com.queueless.repository.HospitalRepository;
import com.queueless.service.AiWaitTimeService;
import com.queueless.service.HospitalService;

@ExtendWith(MockitoExtension.class)
class HospitalServiceTest {

    @Mock
    private HospitalRepository hospitalRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    private HospitalService hospitalService;

    @BeforeEach
    void setUp() {
        hospitalService = new HospitalService(
                hospitalRepository,
                departmentRepository,
                appointmentRepository,
                new AiWaitTimeService("")
        );
    }

    @Test
    void filtersByOrganizationTypeAndKeyword() {
        Hospital bank = new Hospital();
        bank.setId(1L);
        bank.setName("Metro National Bank");
        bank.setOrganizationType("BANK");
        bank.setAddress("Residency Road");
        bank.setCity("Bengaluru");

        Hospital otherBank = new Hospital();
        otherBank.setId(2L);
        otherBank.setName("Union Savings Bank");
        otherBank.setOrganizationType("BANK");
        otherBank.setAddress("MG Road");
        otherBank.setCity("Mumbai");

        when(hospitalRepository.findByOrganizationTypeIgnoreCaseAndActiveTrueOrderByNameAsc("BANK"))
                .thenReturn(List.of(bank, otherBank));
        when(appointmentRepository.countActiveByHospitalAndDate(any(), any())).thenReturn(2L);
        when(departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(any()))
                .thenReturn(List.of());

        List<OrganizationResponse> results = hospitalService.getOrganizations("BANK", "metro");

        assertEquals(1, results.size());
        assertEquals("Metro National Bank", results.get(0).getName());
        assertEquals("BANK", results.get(0).getOrganizationType());
    }
}
