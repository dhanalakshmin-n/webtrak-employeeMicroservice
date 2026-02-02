package com.webtrak.employee.controller;

import com.webtrak.employee.dto.ProfilePictureDto;
import com.webtrak.employee.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Employee profile: profile picture upload only. EMPLOYEE can upload only their own.
 */
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/picture")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ProfilePictureDto> uploadProfilePicture(@RequestParam("file") MultipartFile file) {
        long userId = com.webtrak.employee.security.CurrentUser.requireUserId();
        ProfilePictureDto dto = profileService.uploadProfilePicture(userId, file);
        return ResponseEntity.ok(dto);
    }
}
