package net.landry.sharemebackend.contactprofile.mapper;

import net.landry.sharemebackend.contactprofile.domain.entity.ContactProfile;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileCreateRequest;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileDto;
import net.landry.sharemebackend.contactprofile.dto.ContactProfileUpdateRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ContactProfileMapper {

    ContactProfileDto toDto(ContactProfile entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "isDefault", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ContactProfile toEntity(ContactProfileCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(ContactProfileUpdateRequest request, @MappingTarget ContactProfile entity);
}