package com.hireflow.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JPA entity mapped to the {@code employees} table in MySQL.
 *
 * Only the S3 object URL is stored for the photo — never the binary itself.
 *
 * Data flow: Service builds this object → Repository.save() → MySQL INSERT/UPDATE
 */
@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    /** Date of birth (date only, no time component). */
    @Column(nullable = false)
    private LocalDate dob;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(nullable = false, length = 120)
    private String position;

    /** Public (or bucket) URL of the profile photo in Amazon S3. */
    @Column(nullable = false, length = 512)
    private String photoUrl;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
