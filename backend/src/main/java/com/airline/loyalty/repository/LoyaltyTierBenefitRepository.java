package com.airline.loyalty.repository;

import com.airline.loyalty.entity.LoyaltyTierBenefit;
import com.airline.loyalty.enums.LoyaltyTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoyaltyTierBenefitRepository extends JpaRepository<LoyaltyTierBenefit, Long> {

    Optional<LoyaltyTierBenefit> findByTier(LoyaltyTier tier);
}
