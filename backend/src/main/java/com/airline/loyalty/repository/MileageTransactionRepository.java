package com.airline.loyalty.repository;

import com.airline.loyalty.entity.MileageTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MileageTransactionRepository extends JpaRepository<MileageTransaction, Long> {

    List<MileageTransaction> findByLoyaltyAccountIdOrderByTransactionDateDesc(Long loyaltyAccountId);
}
