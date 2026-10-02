package com.airline.crew.repository;

import com.airline.crew.entity.CrewMember;
import com.airline.crew.enums.CrewRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrewMemberRepository extends JpaRepository<CrewMember, Long> {

    Optional<CrewMember> findByEmployeeId(String employeeId);

    Optional<CrewMember> findByEmail(String email);

    List<CrewMember> findByRoleAndActiveTrue(CrewRole role);

    List<CrewMember> findByActiveTrue();

    List<CrewMember> findByAircraftTypeRatingContainingIgnoreCaseAndActiveTrue(String modelKeyword);
}
