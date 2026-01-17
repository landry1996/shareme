package net.landry.sharemebackend.contactprofile.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.landry.sharemebackend.auth.annotations.IsOwner;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileCreateRequest;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileDto;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileUpdateRequest;
import net.landry.sharemebackend.contactprofile.service.ContactProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contact-profiles")
@RequiredArgsConstructor
public class ContactProfileController {

    private final ContactProfileService contactProfileService;

    @IsOwner
    @PostMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ContactProfileDto createProfile(
            @PathVariable UUID userId,
            @Valid @RequestBody ContactProfileCreateRequest request
    ) {
        return contactProfileService.createProfile(userId, request);
    }

    @IsOwner
    @GetMapping("/users/{userId}")
    public List<ContactProfileDto> getProfilesForUser(@PathVariable UUID userId) {
        return contactProfileService.getProfilesForUser(userId);
    }

    @IsOwner
    @GetMapping("/users/{userId}/{profileId}")
    public ContactProfileDto getProfileForUser(
            @PathVariable UUID userId,
            @PathVariable UUID profileId
    ) {
        return contactProfileService.getProfileForUser(userId, profileId);
    }

    @IsOwner
    @PatchMapping("/users/{userId}/{profileId}")
    public ContactProfileDto updateProfile(
            @PathVariable UUID userId,
            @PathVariable UUID profileId,
            @Valid @RequestBody ContactProfileUpdateRequest request
    ) {
        return contactProfileService.updateProfile(userId, profileId, request);
    }

    @IsOwner
    @PostMapping("/users/{userId}/{profileId}/default")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setDefaultProfile(
            @PathVariable UUID userId,
            @PathVariable UUID profileId
    ) {
        contactProfileService.setDefaultProfile(userId, profileId);
    }
}
