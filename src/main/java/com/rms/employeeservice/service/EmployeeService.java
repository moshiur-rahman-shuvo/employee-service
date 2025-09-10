package com.rms.employeeservice.service;

import com.rms.employeeservice.dto.EmpDeptReqDto;
import com.rms.employeeservice.dto.EmployeeRequestDto;
import com.rms.employeeservice.dto.EmployeeResponseDto;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public interface EmployeeService {
    EmployeeResponseDto createEmployee(EmployeeRequestDto dto);
    List<EmployeeResponseDto> getAllEmployees();
    EmployeeResponseDto getEmployeeById(Long id);
    EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto dto);
    void deleteEmployee(Long id);
    EmployeeResponseDto getEmployeeWithDepartment(Long empId) ;
    EmployeeResponseDto createEmpWithDept(EmpDeptReqDto dto);
}
