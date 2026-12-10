package com.airline.ancillary.dto;

import com.airline.ancillary.enums.DietaryType;

public class InflightMealOptionDto {

    private Long id;
    private Long ancillaryItemId;
    private String mealCode;
    private String name;
    private DietaryType dietaryType;
    private Integer calories;
    private String allergens;
    private boolean isHalalCertified;
    private boolean isKosherCertified;

    public InflightMealOptionDto() {
    }

    public InflightMealOptionDto(Long id, Long ancillaryItemId, String mealCode, String name,
                                DietaryType dietaryType, Integer calories, String allergens,
                                boolean isHalalCertified, boolean isKosherCertified) {
        this.id = id;
        this.ancillaryItemId = ancillaryItemId;
        this.mealCode = mealCode;
        this.name = name;
        this.dietaryType = dietaryType;
        this.calories = calories;
        this.allergens = allergens;
        this.isHalalCertified = isHalalCertified;
        this.isKosherCertified = isKosherCertified;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAncillaryItemId() {
        return ancillaryItemId;
    }

    public void setAncillaryItemId(Long ancillaryItemId) {
        this.ancillaryItemId = ancillaryItemId;
    }

    public String getMealCode() {
        return mealCode;
    }

    public void setMealCode(String mealCode) {
        this.mealCode = mealCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DietaryType getDietaryType() {
        return dietaryType;
    }

    public void setDietaryType(DietaryType dietaryType) {
        this.dietaryType = dietaryType;
    }

    public Integer getCalories() {
        return calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    public String getAllergens() {
        return allergens;
    }

    public void setAllergens(String allergens) {
        this.allergens = allergens;
    }

    public boolean isHalalCertified() {
        return isHalalCertified;
    }

    public void setHalalCertified(boolean halalCertified) {
        isHalalCertified = halalCertified;
    }

    public boolean isKosherCertified() {
        return isKosherCertified;
    }

    public void setKosherCertified(boolean kosherCertified) {
        isKosherCertified = kosherCertified;
    }
}
