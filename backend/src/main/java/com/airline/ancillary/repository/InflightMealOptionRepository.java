package com.airline.ancillary.repository;

import com.airline.ancillary.entity.InflightMealOption;
import com.airline.ancillary.enums.DietaryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InflightMealOptionRepository extends JpaRepository<InflightMealOption, Long> {

    List<InflightMealOption> findByDietaryType(DietaryType dietaryType);

    Optional<InflightMealOption> findByMealCode(String mealCode);
}
