package net.landry.sharemebackend.contactprofile.service;

import net.landry.sharemebackend.contactprofile.dto.ContactProfileCreateRequest;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileDto;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface ContactProfileService {

    ContactProfileDto createProfile(UUID userId, ContactProfileCreateRequest request);

    List<ContactProfileDto> getProfilesForUser(UUID userId);

    ContactProfileDto getProfileForUser(UUID userId, UUID profileId);

    ContactProfileDto updateProfile(UUID userId, UUID profileId, ContactProfileUpdateRequest request);

    void setDefaultProfile(UUID userId, UUID profileId);
}