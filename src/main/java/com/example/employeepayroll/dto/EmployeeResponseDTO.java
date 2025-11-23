package com.example.employeepayroll.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponseDTO {

    private Long id;
    private String employeeCode;
    private String name;
    private String email;
    private String department;

    private Double basicSalary;
    private Double hra;
    private Double da;
    private Double pf;
    private Double grossSalary;
    private Double netSalary;
}
