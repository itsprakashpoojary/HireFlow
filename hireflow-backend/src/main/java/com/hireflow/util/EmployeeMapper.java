package com.hireflow.util;

import com.hireflow.dto.EmployeeResponse;
import com.hireflow.entity.Employee;

/**
 * Small mappers so controllers/services stay free of conversion boilerplate.
 */
public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .dob(employee.getDob())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .position(employee.getPosition())
                .photoUrl(employee.getPhotoUrl())
                .createdAt(employee.getCreatedAt())
                .build();
    }
}
