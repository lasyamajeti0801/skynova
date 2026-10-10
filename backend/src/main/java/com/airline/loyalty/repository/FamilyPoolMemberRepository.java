package com.airline.loyalty.repository;

import com.airline.loyalty.entity.FamilyPoolMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FamilyPoolMemberRepository extends JpaRepository<FamilyPoolMember, Long> {

    List<FamilyPoolMember> findByHeadAccountId(Long headAccountId);

    boolean existsByHeadAccountIdAndMemberAccountId(Long headAccountId, Long memberAccountId);
}
