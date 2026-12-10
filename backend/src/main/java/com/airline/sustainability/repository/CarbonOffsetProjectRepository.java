package com.airline.sustainability.repository;

import com.airline.sustainability.entity.CarbonOffsetProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarbonOffsetProjectRepository extends JpaRepository<CarbonOffsetProject, Long> {

    List<CarbonOffsetProject> findByIsActiveTrue();
}
