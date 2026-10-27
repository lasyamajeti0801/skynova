package com.airline.sustainability.dto;

import com.airline.sustainability.enums.OffsetProjectType;

import java.math.BigDecimal;

public class CarbonOffsetProjectDto {

    private Long id;
    private String projectName;
    private OffsetProjectType projectType;
    private String projectTypeDescription;
    private String certificationStandard;
    private BigDecimal costPerMetricTon;
    private boolean isActive;

    public CarbonOffsetProjectDto() {
    }

    public CarbonOffsetProjectDto(Long id, String projectName, OffsetProjectType projectType,
                                 String projectTypeDescription, String certificationStandard,
                                 BigDecimal costPerMetricTon, boolean isActive) {
        this.id = id;
        this.projectName = projectName;
        this.projectType = projectType;
        this.projectTypeDescription = projectTypeDescription;
        this.certificationStandard = certificationStandard;
        this.costPerMetricTon = costPerMetricTon;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getProjectTypeDescription() {
        return projectTypeDescription;
    }

    public void setProjectTypeDescription(String projectTypeDescription) {
        this.projectTypeDescription = projectTypeDescription;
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
