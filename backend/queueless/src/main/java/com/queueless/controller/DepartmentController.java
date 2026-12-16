package com.queueless.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.queueless.dto.DepartmentResponse;
import com.queueless.dto.HourlyForecastResponse;
import com.queueless.service.DepartmentService;

@RestController
@RequestMapping({"/api/hospitals/{hospitalId}/departments", "/api/organizations/{hospitalId}/departments"})
@CrossOrigin(origins = "*")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public List<DepartmentResponse> getDepartments(
            @PathVariable Long hospitalId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return departmentService.getDepartmentsByHospital(hospitalId, date);
    }

    @GetMapping("/{departmentId}/forecast")
    public List<HourlyForecastResponse> getDepartmentForecast(
            @PathVariable Long hospitalId,
            @PathVariable Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return departmentService.getDepartmentForecast(departmentId, date);
    }
}
