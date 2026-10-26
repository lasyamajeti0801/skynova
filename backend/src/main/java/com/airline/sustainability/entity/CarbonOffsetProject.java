package com.airline.sustainability.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.sustainability.enums.OffsetProjectType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "carbon_offset_projects")
public class CarbonOffsetProject extends BaseEntity {

    @Column(name = "project_name", nullable = false, length = 150)
    private String projectName;

    @Enumerated(EnumType.STRING)
    @Column(name = "project_type", nullable = false, length = 50)
    private OffsetProjectType projectType;

    @Column(name = "certification_standard", nullable = false, length = 50)
    private String certificationStandard;

    @Column(name = "cost_per_metric_ton", nullable = false, precision = 8, scale = 2)
    private BigDecimal costPerMetricTon = new BigDecimal("18.50");

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public CarbonOffsetProject() {
    }

    public CarbonOffsetProject(String projectName, OffsetProjectType projectType,
                               String certificationStandard, BigDecimal costPerMetricTon,
                               boolean isActive) {
        this.projectName = projectName;
        this.projectType = projectType;
        this.certificationStandard = certificationStandard;
        this.costPerMetricTon = costPerMetricTon != null ? costPerMetricTon : new BigDecimal("18.50");
        this.isActive = isActive;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public OffsetProjectType getProjectType() {
        return projectType;
    }

    public void setProjectType(OffsetProjectType projectType) {
        this.projectType = projectType;
    }

    public String getCertificationStandard() {
        return certificationStandard;
    }

    public void setCertificationStandard(String certificationStandard) {
        this.certificationStandard = certificationStandard;
    }

    public BigDecimal getCostPerMetricTon() {
        return costPerMetricTon;
    }

    public void setCostPerMetricTon(BigDecimal costPerMetricTon) {
        this.costPerMetricTon = costPerMetricTon;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
