package net.landry.sharemebackend.device.repository;

import net.landry.sharemebackend.device.domain.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    List<Device> findByUserIdAndActiveTrue(UUID userId);

    Optional<Device> findByUserIdAndDeviceId(UUID userId, String deviceId);
    long countByUserIdAndActiveTrue(UUID userId);
}
