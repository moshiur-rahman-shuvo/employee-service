package com.rms.employeeservice.dto;

import lombok.Data;

@Data
public class EmployeeResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private Long departmentId ;
    private String designation ;
}
