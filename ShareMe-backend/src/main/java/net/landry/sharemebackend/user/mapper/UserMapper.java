package net.landry.sharemebackend.user.mapper;

import net.landry.sharemebackend.user.domain.entity.User;
import net.landry.sharemebackend.user.dto.UserDto;
import net.landry.sharemebackend.user.dto.UserUpdateRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromRequest(UserUpdateRequest request, @MappingTarget User user);
}
