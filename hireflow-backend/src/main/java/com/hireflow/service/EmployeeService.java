package com.hireflow.service;

import com.hireflow.dto.EmployeeRequest;
import com.hireflow.dto.EmployeeResponse;
import com.hireflow.entity.Employee;
import com.hireflow.exception.BadRequestException;
import com.hireflow.exception.ResourceNotFoundException;
import com.hireflow.repository.EmployeeRepository;
import com.hireflow.util.EmployeeMapper;
import com.hireflow.util.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Business logic for employee applications.
 *
 * Data flow:
 *   Controller → EmployeeService → (S3Service for photos) → EmployeeRepository → MySQL
 */
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final S3Service s3Service;

    @Transactional
    public EmployeeResponse create(EmployeeRequest request, MultipartFile photo) {
        FileUtil.validateImage(photo);

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("An application with this email already exists");
        }

        String photoUrl = s3Service.uploadImage(photo);

        Employee employee = Employee.builder()
                .name(request.getName().trim())
                .dob(request.getDob())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .position(request.getPosition().trim())
                .photoUrl(photoUrl)
                .build();

        return EmployeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return EmployeeMapper.toResponse(getOrThrow(id));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request, MultipartFile photo) {
        Employee employee = getOrThrow(id);

        if (employeeRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new BadRequestException("Another application already uses this email");
        }

        employee.setName(request.getName().trim());
        employee.setDob(request.getDob());
        employee.setEmail(request.getEmail().trim().toLowerCase());
        employee.setPhone(request.getPhone().trim());
        employee.setPosition(request.getPosition().trim());

        // Replace photo only when a new file is provided
        if (photo != null && !photo.isEmpty()) {
            FileUtil.validateImage(photo);
            String oldUrl = employee.getPhotoUrl();
            String newUrl = s3Service.uploadImage(photo);
            employee.setPhotoUrl(newUrl);
            s3Service.deleteImage(oldUrl);
        }

        return EmployeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = getOrThrow(id);
        String photoUrl = employee.getPhotoUrl();
        employeeRepository.delete(employee);
        s3Service.deleteImage(photoUrl);
    }

    /**
     * Loads photo bytes from S3 for GET /employees/{id}/photo.
     * Flutter displays this proxy URL so private buckets still work.
     */
    @Transactional(readOnly = true)
    public S3Service.S3ObjectData getPhoto(Long id) {
        Employee employee = getOrThrow(id);
        return s3Service.downloadImage(employee.getPhotoUrl());
    }

    private Employee getOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }
}
