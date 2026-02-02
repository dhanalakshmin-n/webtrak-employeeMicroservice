package com.webtrak.employee.service;

import com.webtrak.employee.dto.ProfilePictureDto;
import org.springframework.web.multipart.MultipartFile;

/**
 * Employee profile: profile picture upload only.
 */
public interface ProfileService {

    ProfilePictureDto uploadProfilePicture(Long userId, MultipartFile file);
}
