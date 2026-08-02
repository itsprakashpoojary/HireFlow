package com.hireflow.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Safe response shape returned to Flutter clients.
 * Mirrors the entity but keeps the API contract explicit.
 */
@Data
@Builder
public class EmployeeResponse {

    private Long id;
    private String name;
    private LocalDate dob;
    private String email;
    private String phone;
    private String position;
    private String photoUrl;
    private LocalDateTime createdAt;
}
