package com.queueless.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.queueless.dto.OrganizationResponse;
import com.queueless.service.HospitalService;

@RestController
@RequestMapping({"/api/hospitals", "/api/organizations"})
@CrossOrigin(origins = "*")
public class HospitalController {

    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    @GetMapping
    public List<OrganizationResponse> getAllOrganizations(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        return hospitalService.getOrganizations(type, keyword);
    }

    @GetMapping("/search")
    public List<OrganizationResponse> searchOrganizations(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        return hospitalService.getOrganizations(type, keyword);
    }
}
