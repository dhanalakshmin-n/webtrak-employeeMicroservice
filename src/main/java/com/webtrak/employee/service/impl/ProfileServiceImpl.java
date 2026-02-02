package com.webtrak.employee.service.impl;

import com.webtrak.employee.dto.ProfilePictureDto;
import com.webtrak.employee.entity.Employee;
import com.webtrak.employee.exception.BusinessException;
import com.webtrak.employee.repository.EmployeeRepository;
import com.webtrak.employee.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Profile picture: store file on disk, save path in employee_schema.employees.
 */
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final EmployeeRepository employeeRepository;

    @Value("${profile.upload-dir:uploads/profiles}")
    private String uploadDirValue;

    private String getUploadDir() {
        return uploadDirValue != null ? uploadDirValue : "uploads/profiles";
    }

    @Override
    @Transactional
    public ProfilePictureDto uploadProfilePicture(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File is required and cannot be empty.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("Only image files are allowed.");
        }
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseGet(() -> employeeRepository.save(Employee.builder().userId(userId).build()));

        String ext = contentType.split("/")[1];
        if (ext == null || ext.isBlank()) ext = "jpg";
        String filename = userId + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        Path dir = Paths.get(getUploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new BusinessException("Could not create upload directory: " + e.getMessage());
        }
        Path target = dir.resolve(filename);
        try {
            file.transferTo(target.toFile());
        } catch (IOException e) {
            throw new BusinessException("Could not save file: " + e.getMessage());
        }
        String relativePath = getUploadDir() + "/" + filename;
        employee.setProfilePicturePath(relativePath);
        employeeRepository.save(employee);
        return new ProfilePictureDto(relativePath);
    }
}
