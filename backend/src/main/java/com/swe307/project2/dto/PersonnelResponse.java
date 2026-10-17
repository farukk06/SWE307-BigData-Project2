
package com.swe307.project2.dto;

public record PersonnelResponse(
        Integer employeeNumber,
        String employeeName,
        String job,
        String managerName,
        Integer salary,
        Integer commission,
        String departmentName
) {
}
