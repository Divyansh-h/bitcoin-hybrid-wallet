package com.arcane.user.service;

import com.arcane.common.dto.UserDto;
import com.arcane.common.exception.ResourceNotFoundException;
import com.arcane.user.model.UserProfile;
import com.arcane.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepository userProfileRepository;

    public UserDto getUserById(UUID id) {
        UserProfile profile = userProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return toUserDto(profile);
    }

    public List<UserDto> getAllUsers() {
        return userProfileRepository.findAll().stream()
                .map(this::toUserDto)
                .collect(Collectors.toList());
    }

    public List<UserDto> getUsersByRole(String role) {
        return userProfileRepository.findByRole(role).stream()
                .map(this::toUserDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto updateUser(UUID id, String name, String bio, String avatarUrl) {
        UserProfile profile = userProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (name != null) profile.setName(name);
        if (bio != null) profile.setBio(bio);
        if (avatarUrl != null) profile.setAvatarUrl(avatarUrl);

        profile = userProfileRepository.save(profile);
        log.info("Updated user profile: {}", id);
        return toUserDto(profile);
    }

    @Transactional
    public void createUserFromEvent(UUID id, String email, String name, String role) {
        if (userProfileRepository.existsById(id)) {
            log.debug("User profile already exists: {}", id);
            return;
        }

        UserProfile profile = UserProfile.builder()
                .id(id)
                .email(email)
                .name(name)
                .role(role)
                .build();

        userProfileRepository.save(profile);
        log.info("Created user profile from event: {}", id);
    }

    private UserDto toUserDto(UserProfile profile) {
        return UserDto.builder()
                .id(profile.getId())
                .email(profile.getEmail())
                .name(profile.getName())
                .role(profile.getRole())
                .build();
    }
}
