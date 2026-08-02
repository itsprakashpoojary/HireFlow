package com.hireflow.controller;

import com.hireflow.dto.ApiResponse;
import com.hireflow.dto.EmployeeRequest;
import com.hireflow.dto.EmployeeResponse;
import com.hireflow.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * REST entry point consumed by the Flutter app.
 *
 * Flutter → HTTP → EmployeeController → EmployeeService → Repository / S3
 */
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * POST /employees — multipart form:
     * name, dob (yyyy-MM-dd), email, phone, position, photo (file)
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<EmployeeResponse>> create(
            @RequestParam String name,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dob,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String position,
            @RequestPart("photo") MultipartFile photo) {

        EmployeeRequest request = buildRequest(name, dob, email, phone, position);
        EmployeeResponse created = employeeService.create(request, photo);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted successfully", created));
    }

    /** GET /employees — list all applications for the recruiter view. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok("Employees retrieved", employeeService.findAll()));
    }

    /** GET /employees/{id} — full detail for one application. */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Employee retrieved", employeeService.findById(id)));
    }

    /**
     * GET /employees/{id}/photo — streams the S3 image through the API.
     * Used by Flutter because private S3 object URLs are not browser-readable.
     * MySQL still stores only the S3 URL; this endpoint never stores binary data.
     */
    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
        var photo = employeeService.getPhoto(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=300")
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .body(photo.bytes());
    }

    /**
     * PUT /employees/{id} — update fields; photo is optional.
     * If a new photo is sent, the old S3 object is deleted.
     */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<EmployeeResponse>> update(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dob,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String position,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {

        EmployeeRequest request = buildRequest(name, dob, email, phone, position);
        EmployeeResponse updated = employeeService.update(id, request, photo);
        return ResponseEntity.ok(ApiResponse.ok("Employee updated successfully", updated));
    }

    /** DELETE /employees/{id} — remove MySQL row and S3 photo. */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Employee deleted successfully", null));
    }

    private EmployeeRequest buildRequest(
            String name, LocalDate dob, String email, String phone, String position) {
        EmployeeRequest request = new EmployeeRequest();
        request.setName(name);
        request.setDob(dob);
        request.setEmail(email);
        request.setPhone(phone);
        request.setPosition(position);

        // Manual validation so multipart endpoints still use the DTO rules
        if (name == null || name.isBlank()) {
            throw new com.hireflow.exception.BadRequestException("Name is required");
        }
        if (dob == null) {
            throw new com.hireflow.exception.BadRequestException("Date of birth is required");
        }
        if (email == null || email.isBlank()) {
            throw new com.hireflow.exception.BadRequestException("Email is required");
        }
        if (phone == null || phone.isBlank()) {
            throw new com.hireflow.exception.BadRequestException("Phone is required");
        }
        if (position == null || position.isBlank()) {
            throw new com.hireflow.exception.BadRequestException("Position is required");
        }
        return request;
    }
}
