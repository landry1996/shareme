package net.landry.sharemebackend.audit.mapper;

import net.landry.sharemebackend.audit.domain.entity.ScanEvent;
import net.landry.sharemebackend.audit.dto.ScanEventDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ScanEventMapper {

    ScanEventDto toDto(ScanEvent entity);

    List<ScanEventDto> toDtoList(List<ScanEvent> entities);
}
