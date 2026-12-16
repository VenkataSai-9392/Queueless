package com.queueless.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.queueless.entity.Appointment;
import com.queueless.entity.Department;
import com.queueless.entity.Hospital;
import com.queueless.entity.User;
import com.queueless.repository.AppointmentRepository;
import com.queueless.repository.DepartmentRepository;
import com.queueless.repository.HospitalRepository;
import com.queueless.repository.UserRepository;

/**
 * Seeds diverse organizations (Hospitals, Clinics, Banks, Government & Service Centres),
 * their departments/service desks, and initial live queue activity when missing.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final HospitalRepository hospitalRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    public DataSeeder(
            HospitalRepository hospitalRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            AppointmentRepository appointmentRepository) {
        this.hospitalRepository = hospitalRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedOrganizationsAndDepartments();
        seedInitialLiveQueues();
    }

    private void seedOrganizationsAndDepartments() {
        Department firstCardio = null;

        Hospital cityCare = ensureOrganization(
                "City Care Multispeciality Hospital",
                "HOSPITAL",
                "42 Health Avenue, MG Road",
                "Bengaluru",
                "+91 80 4123 7800",
                "care@citycarehospital.org",
                "24/7 multispeciality hospital with digital OPD token triage and smart queue routing.",
                "07:00 AM - 10:00 PM",
                12,
                3
        );
        if (departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(cityCare.getId()).isEmpty()) {
            createDept(cityCare, "General Medicine", "Primary physician consultations & fever clinic", 9, 3);
            firstCardio = createDept(cityCare, "Cardiology OPD", "Heart health evaluations, ECG & specialist review", 14, 2);
            createDept(cityCare, "Orthopedics", "Bone, joint, fracture & physiotherapy consults", 12, 2);
            createDept(cityCare, "Pediatrics", "Child immunization & wellness checkups", 10, 2);
        }

        Hospital apolloMetro = ensureOrganization(
                "Metro Heart & Diagnostic Hospital",
                "HOSPITAL",
                "118 Ring Road, Indiranagar",
                "Bengaluru",
                "+91 80 4290 1122",
                "desk@metroheart.org",
                "Tertiary cardiac, diagnostics, and surgical outpatient center.",
                "08:00 AM - 09:00 PM",
                13,
                3
        );
        if (departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(apolloMetro.getId()).isEmpty()) {
            createDept(apolloMetro, "Diagnostics & Lab", "Blood panels, ultrasound & scan check-in", 7, 4);
            createDept(apolloMetro, "Neurology", "Brain & nerve specialist consultations", 15, 2);
            createDept(apolloMetro, "Pharmacy & Discharge", "Prescription pickup & billing clearance", 6, 3);
        }

        Hospital sunriseClinic = ensureOrganization(
                "Sunrise Family & Specialty Clinic",
                "CLINIC",
                "19 Parkview Plaza, Koramangala",
                "Bengaluru",
                "+91 80 2553 4901",
                "hello@sunriseclinic.in",
                "Neighborhood clinic offering fast specialist slots with minimal wait times.",
                "08:30 AM - 08:30 PM",
                8,
                2
        );
        if (departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(sunriseClinic.getId()).isEmpty()) {
            createDept(sunriseClinic, "Dental Care", "Routine dental checkup, scaling & root canal consult", 12, 2);
            createDept(sunriseClinic, "Dermatology", "Skin, hair & allergy consultations", 9, 2);
            createDept(sunriseClinic, "Eye & Vision Care", "Optometry & ophthalmology screening", 8, 2);
        }

        Hospital metroBank = ensureOrganization(
                "Metro National Bank - Main Branch",
                "BANK",
                "75 Finance Tower, Residency Road",
                "Bengaluru",
                "+91 80 2221 9080",
                "support@metronationalbank.in",
                "Full-service retail banking branch with AI queue estimates per counter.",
                "09:30 AM - 04:30 PM",
                9,
                4
        );
        if (departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(metroBank.getId()).isEmpty()) {
            createDept(metroBank, "Account & KYC Desk", "New accounts, KYC updates & debit card services", 10, 2);
            createDept(metroBank, "Cash & Teller Counter", "Deposits, withdrawals & demand drafts", 5, 4);
            createDept(metroBank, "Loan & Mortgage Advisory", "Home, auto & personal loan documentation", 16, 2);
        }

        Hospital civicKendra = ensureOrganization(
                "Civic Citizen & Passport Seva Kendra",
                "GOVERNMENT",
                "102 Janaseva Bhavan, Rajajinagar",
                "Bengaluru",
                "+91 80 2334 5500",
                "helpdesk@civickendra.gov.in",
                "Integrated government citizen service desk for passports, RTO & certificates.",
                "09:00 AM - 05:30 PM",
                11,
                5
        );
        if (departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(civicKendra.getId()).isEmpty()) {
            createDept(civicKendra, "Passport Verification", "Biometrics & document verification counter", 12, 3);
            createDept(civicKendra, "Driving License & RTO", "License renewal, learner test & RC updates", 10, 3);
            createDept(civicKendra, "Revenue & Certificates", "Birth, income & residence certificate issuance", 8, 2);
        }

        Hospital apexService = ensureOrganization(
                "Apex Telecom & Utility Service Hub",
                "SERVICE_CENTRE",
                "88 Tech Arcade, Whitefield",
                "Bengaluru",
                "+91 80 4901 3344",
                "care@apexhub.co.in",
                "One-stop customer service center for telecom, broadband & device support.",
                "10:00 AM - 08:00 PM",
                7,
                3
        );
        if (departmentRepository.findByHospital_IdAndActiveTrueOrderByDepartmentNameAsc(apexService.getId()).isEmpty()) {
            createDept(apexService, "SIM & Broadband Desk", "New connections, eSIM activation & fiber upgrades", 7, 3);
            createDept(apexService, "Billing & Plan Support", "Invoice resolution & corporate plan changes", 6, 2);
            createDept(apexService, "Device Repair Counter", "Hardware diagnostics & warranty drop-off", 11, 2);
        }

        if (firstCardio != null) {
            seedQueueForDepartment(firstCardio, 4);
        }
    }

    private Hospital ensureOrganization(
            String name,
            String organizationType,
            String address,
            String city,
            String contactNumber,
            String email,
            String description,
            String openingHours,
            int avgServiceMinutes,
            int activeCounters) {

        return hospitalRepository.findByNameIgnoreCase(name)
                .map(existing -> {
                    boolean changed = false;
                    if (existing.getOrganizationType() == null || existing.getOrganizationType().isBlank()) {
                        existing.setOrganizationType(organizationType);
                        changed = true;
                    }
                    if (existing.getCity() == null || existing.getCity().isBlank()) {
                        existing.setCity(city);
                        changed = true;
                    }
                    if (existing.getOpeningHours() == null || existing.getOpeningHours().isBlank()) {
                        existing.setOpeningHours(openingHours);
                        changed = true;
                    }
                    return changed ? hospitalRepository.save(existing) : existing;
                })
                .orElseGet(() -> {
                    Hospital h = new Hospital();
                    h.setName(name);
                    h.setOrganizationType(organizationType);
                    h.setAddress(address);
                    h.setCity(city);
                    h.setContactNumber(contactNumber);
                    h.setEmail(email);
                    h.setDescription(description);
                    h.setOpeningHours(openingHours);
                    h.setAvgServiceMinutes(avgServiceMinutes);
                    h.setActiveCounters(activeCounters);
                    h.setActive(true);
                    return hospitalRepository.save(h);
                });
    }

    private Department createDept(
            Hospital hospital,
            String name,
            String description,
            int avgServiceMinutes,
            int activeCounters) {
        Department d = new Department();
        d.setHospital(hospital);
        d.setDepartmentName(name);
        d.setDescription(description);
        d.setAvgServiceMinutes(avgServiceMinutes);
        d.setActiveCounters(activeCounters);
        d.setActive(true);
        return departmentRepository.save(d);
    }

    private void seedInitialLiveQueues() {
        List<Department> allDepartments = departmentRepository.findAll();
        if (allDepartments.isEmpty()) {
            return;
        }

        LocalDate today = LocalDate.now();
        // Seed a realistic baseline queue in a few departments if today has zero appointments yet
        long anyToday = allDepartments.stream()
                .mapToLong(d -> appointmentRepository.countActiveInQueue(d.getId(), today))
                .sum();
        if (anyToday > 0) {
            return;
        }

        for (int i = 0; i < Math.min(allDepartments.size(), 8); i++) {
            Department dept = allDepartments.get(i);
            int waitingCount = 2 + (i % 4);
            seedQueueForDepartment(dept, waitingCount);
        }
    }

    private void seedQueueForDepartment(Department department, int count) {
        LocalDate today = LocalDate.now();
        if (appointmentRepository.findLastToken(department.getId(), today) > 0) {
            return;
        }

        User demoUser = userRepository.findByEmail("queue.traffic@queueless.local")
                .orElseGet(() -> {
                    User u = new User();
                    u.setFullName("Walk-in Queue Pool");
                    u.setEmail("queue.traffic@queueless.local");
                    u.setPhone("9000000000");
                    u.setPassword(new BCryptPasswordEncoder().encode("QueuePool#2026"));
                    return userRepository.save(u);
                });

        for (int token = 1; token <= count; token++) {
            Appointment a = new Appointment();
            a.setUser(demoUser);
            a.setDepartment(department);
            a.setAppointmentDate(today);
            a.setTokenNumber(token);
            a.setStatus(token == 1 ? "IN_PROGRESS" : "WAITING");
            a.setPeopleAheadAtBooking(token - 1);
            a.setEstimatedWaitMinutes((token - 1) * department.getAvgServiceMinutes()
                    / Math.max(1, department.getActiveCounters()));
            appointmentRepository.save(a);
        }
    }
}
