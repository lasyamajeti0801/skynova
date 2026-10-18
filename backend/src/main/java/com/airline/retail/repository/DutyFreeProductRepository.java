package com.airline.retail.repository;

import com.airline.retail.entity.DutyFreeProduct;
import com.airline.retail.enums.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DutyFreeProductRepository extends JpaRepository<DutyFreeProduct, Long> {

    List<DutyFreeProduct> findByIsActiveTrue();

    List<DutyFreeProduct> findByCategoryAndIsActiveTrue(ProductCategory category);

    Optional<DutyFreeProduct> findBySku(String sku);
}
