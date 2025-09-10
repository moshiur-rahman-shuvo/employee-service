package com.rms.employeeservice.service;

import com.rms.employeeservice.dto.DepartmentDto;
import com.rms.employeeservice.feignClients.DepartmentClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

@Service
public class DepartmentClientService {

    private final DepartmentClient departmentClient;

    public DepartmentClientService(DepartmentClient departmentClient) {
        this.departmentClient = departmentClient;
    }

    @CircuitBreaker(name = "departmentService", fallbackMethod = "fallbackDepartment")
    @Retry(name = "departmentService")
    public DepartmentDto getDepartmentById(Long id) {
        return departmentClient.getDepartmentById(id);
    }

    public DepartmentDto fallbackDepartment(Long id, Throwable t) {
        return new DepartmentDto() ;
    }

    @Retry(name = "departmentService")
    public DepartmentDto getDepartmentById1(Long id) {
        DepartmentDto departmentDto=new DepartmentDto();
        try {
            departmentDto = departmentClient.getDepartmentById(id);
        }
        catch (Exception e) {
            throw e;
        }
        return departmentDto;
    }

}
