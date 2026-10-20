package com.airline.cargo.repository;

import com.airline.cargo.entity.CargoUldManifestItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CargoUldManifestItemRepository extends JpaRepository<CargoUldManifestItem, Long> {

    List<CargoUldManifestItem> findByUldId(Long uldId);

    List<CargoUldManifestItem> findByAwbId(Long awbId);
}
