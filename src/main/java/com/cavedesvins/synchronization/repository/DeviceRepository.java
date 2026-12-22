package com.cavedesvins.synchronization.repository;

import com.cavedesvins.synchronization.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findByDeviceUuid(String deviceUuid);
    boolean existsByDeviceUuid(String deviceUuid);
}
