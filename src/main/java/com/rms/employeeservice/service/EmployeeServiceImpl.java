package com.rms.employeeservice.service;

import com.rms.employeeservice.dto.DepartmentDto;
import com.rms.employeeservice.dto.EmpDeptReqDto;
import com.rms.employeeservice.dto.EmployeeRequestDto;
import com.rms.employeeservice.dto.EmployeeResponseDto;
import com.rms.employeeservice.entity.Employee;
import com.rms.employeeservice.feignClients.DepartmentClient;
import com.rms.employeeservice.repository.EmployeeRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@AllArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final DepartmentClientService departmentService;
    private final DepartmentClient departmentClient;

    @Override
    public EmployeeResponseDto createEmployee(EmployeeRequestDto dto) {
        Employee employee = modelMapper.map(dto, Employee.class);
        employee.setId(null);
        Employee saved = employeeRepository.save(employee);
        return modelMapper.map(saved, EmployeeResponseDto.class);
    }

    @Override
    public List<EmployeeResponseDto> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(emp -> modelMapper.map(emp, EmployeeResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeResponseDto getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        return modelMapper.map(employee, EmployeeResponseDto.class);
    }

    @Override
    public EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setDepartmentId(dto.getDepartmentId());
        employee.setDesignation(dto.getDesignation());
        Employee updated = employeeRepository.save(employee);
        return modelMapper.map(updated, EmployeeResponseDto.class);
    }

    @Override
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }

    public EmployeeResponseDto getEmployeeWithDepartment(Long empId) {
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        DepartmentDto dept = departmentService.getDepartmentById(emp.getDepartmentId());

        EmployeeResponseDto employeeResponseDto = new EmployeeResponseDto();
        employeeResponseDto.setId(emp.getId());
        employeeResponseDto.setFirstName(emp.getFirstName());
        employeeResponseDto.setLastName(emp.getLastName());
        employeeResponseDto.setDepartmentId(dept.getId());
        employeeResponseDto.setDesignation(emp.getDesignation());
        return employeeResponseDto;
    }

    @Override
    public EmployeeResponseDto createEmpWithDept(EmpDeptReqDto empDeptReqDto) {
        DepartmentDto createdDept = null;
        EmployeeResponseDto employeeResponseDto = null;

        try {
            createdDept = departmentClient.createDepartment(
                    new DepartmentDto(
                            null,
                            empDeptReqDto.getDepartmentName(),
                            empDeptReqDto.getDepartmentCode(),
                            empDeptReqDto.getDepartmentAddress(),
                            empDeptReqDto.getDepartmentHod()
                    )
            );

            Employee employee = new Employee();
            employee.setFirstName(empDeptReqDto.getFirstName());
            employee.setLastName(empDeptReqDto.getLastName());
            employee.setDepartmentId(createdDept.getId());
            employee.setDesignation(empDeptReqDto.getDesignation());

            Employee savedEmp = employeeRepository.save(employee);

            employeeResponseDto = new EmployeeResponseDto();
            employeeResponseDto.setId(savedEmp.getId());
            employeeResponseDto.setFirstName(savedEmp.getFirstName());
            employeeResponseDto.setLastName(savedEmp.getLastName());
            employeeResponseDto.setDepartmentId(createdDept.getId());
            employeeResponseDto.setDesignation(savedEmp.getDesignation());

            if ("fail".equalsIgnoreCase(empDeptReqDto.getFirstName())) {
                throw new RuntimeException("Forcing rollback simulation");
            }

        } catch (Exception e) {
            if (createdDept != null && createdDept.getId() != null) {
                try {
                    departmentClient.deleteDepartment(createdDept.getId());
                } catch (Exception rollbackEx) {
                    log.error("Failed to rollback Department creation for id={}", createdDept.getId(), rollbackEx);
                }
            }
            throw e;
        }

        return employeeResponseDto;
    }
}


