package com.rms.employeeservice.feignClients;

import com.rms.employeeservice.dto.DepartmentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "department-service")
public interface DepartmentClient {

    @GetMapping("/api/v1/departments/{id}")
    DepartmentDto getDepartmentById(@PathVariable("id") Long id);

    @PostMapping("/api/v1/departments")
    DepartmentDto createDepartment(@RequestBody DepartmentDto departmentDto);

    @DeleteMapping("/api/v1/departments/{id}")
    void deleteDepartment(@PathVariable("id") Long id);
}

