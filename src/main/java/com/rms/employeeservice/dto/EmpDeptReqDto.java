package com.rms.employeeservice.dto;

import lombok.Data;

@Data
public class EmpDeptReqDto {
    private String firstName;
    private String lastName;
    private String designation ;
    private String departmentName ;
    private String departmentCode ;
    private String departmentAddress ;
    private String departmentHod ;
}
