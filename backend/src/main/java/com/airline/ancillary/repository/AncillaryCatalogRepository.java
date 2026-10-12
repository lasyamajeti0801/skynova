package com.airline.ancillary.repository;

import com.airline.ancillary.entity.AncillaryItem;
import com.airline.ancillary.enums.AncillaryCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AncillaryCatalogRepository extends JpaRepository<AncillaryItem, Long> {

    List<AncillaryItem> findByIsActiveTrue();

    List<AncillaryItem> findByCategoryAndIsActiveTrue(AncillaryCategory category);

    Optional<AncillaryItem> findByServiceCode(String serviceCode);
}
