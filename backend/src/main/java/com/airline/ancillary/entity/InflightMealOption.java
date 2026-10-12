package com.airline.ancillary.entity;

import com.airline.ancillary.enums.DietaryType;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "inflight_meal_options")
public class InflightMealOption extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ancillary_item_id")
    private AncillaryItem ancillaryItem;

    @Column(name = "meal_code", nullable = false, unique = true, length = 20)
    private String mealCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "dietary_type", nullable = false, length = 50)
    private DietaryType dietaryType;

    @Column(name = "calories")
    private Integer calories;

    @Column(name = "allergens", length = 100)
    private String allergens;

    @Column(name = "is_halal_certified", nullable = false)
    private boolean isHalalCertified = false;

    @Column(name = "is_kosher_certified", nullable = false)
    private boolean isKosherCertified = false;

    public InflightMealOption() {
    }

    public InflightMealOption(AncillaryItem ancillaryItem, String mealCode, String name,
                              DietaryType dietaryType, Integer calories, String allergens,
                              boolean isHalalCertified, boolean isKosherCertified) {
        this.ancillaryItem = ancillaryItem;
        this.mealCode = mealCode;
        this.name = name;
        this.dietaryType = dietaryType;
        this.calories = calories;
        this.allergens = allergens;
        this.isHalalCertified = isHalalCertified;
        this.isKosherCertified = isKosherCertified;
    }

    public AncillaryItem getAncillaryItem() {
        return ancillaryItem;
    }

    public void setAncillaryItem(AncillaryItem ancillaryItem) {
        this.ancillaryItem = ancillaryItem;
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
