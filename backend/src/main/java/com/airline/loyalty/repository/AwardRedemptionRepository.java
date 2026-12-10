package com.airline.loyalty.repository;

import com.airline.loyalty.entity.AwardRedemption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AwardRedemptionRepository extends JpaRepository<AwardRedemption, Long> {

    List<AwardRedemption> findByLoyaltyAccountIdOrderByCreatedAtDesc(Long loyaltyAccountId);

    Optional<AwardRedemption> findByRedemptionCode(String redemptionCode);
}
