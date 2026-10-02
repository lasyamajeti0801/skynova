package com.airline.crew.dto;

import java.util.List;

public class FtlComplianceResultDto {

    private Long crewMemberId;
    private String employeeId;
    private String crewName;
    private boolean compliant;
    private double restHoursSinceLastDuty;
    private double minimumRestHoursRequired;
    private int projectedDutyMinutes;
    private int maxFlightDutyPeriodMinutes;
    private boolean licenseValid;
    private boolean medicalValid;
    private boolean typeRatingValid;
    private List<String> violations;

    public FtlComplianceResultDto() {
    }

    public FtlComplianceResultDto(Long crewMemberId, String employeeId, String crewName,
                                  boolean compliant, double restHoursSinceLastDuty,
                                  double minimumRestHoursRequired, int projectedDutyMinutes,
                                  int maxFlightDutyPeriodMinutes, boolean licenseValid,
                                  boolean medicalValid, boolean typeRatingValid,
                                  List<String> violations) {
        this.crewMemberId = crewMemberId;
        this.employeeId = employeeId;
        this.crewName = crewName;
        this.compliant = compliant;
        this.restHoursSinceLastDuty = restHoursSinceLastDuty;
        this.minimumRestHoursRequired = minimumRestHoursRequired;
        this.projectedDutyMinutes = projectedDutyMinutes;
        this.maxFlightDutyPeriodMinutes = maxFlightDutyPeriodMinutes;
        this.licenseValid = licenseValid;
        this.medicalValid = medicalValid;
        this.typeRatingValid = typeRatingValid;
        this.violations = violations;
    }

    public Long getCrewMemberId() {
        return crewMemberId;
    }

    public void setCrewMemberId(Long crewMemberId) {
        this.crewMemberId = crewMemberId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getCrewName() {
        return crewName;
    }

    public void setCrewName(String crewName) {
        this.crewName = crewName;
    }

    public boolean isCompliant() {
        return compliant;
    }

    public void setCompliant(boolean compliant) {
        this.compliant = compliant;
    }

    public double getRestHoursSinceLastDuty() {
        return restHoursSinceLastDuty;
    }

    public void setRestHoursSinceLastDuty(double restHoursSinceLastDuty) {
        this.restHoursSinceLastDuty = restHoursSinceLastDuty;
    }

    public double getMinimumRestHoursRequired() {
        return minimumRestHoursRequired;
    }

    public void setMinimumRestHoursRequired(double minimumRestHoursRequired) {
        this.minimumRestHoursRequired = minimumRestHoursRequired;
    }

    public int getProjectedDutyMinutes() {
        return projectedDutyMinutes;
    }

    public void setProjectedDutyMinutes(int projectedDutyMinutes) {
        this.projectedDutyMinutes = projectedDutyMinutes;
    }

    public int getMaxFlightDutyPeriodMinutes() {
        return maxFlightDutyPeriodMinutes;
    }

    public void setMaxFlightDutyPeriodMinutes(int maxFlightDutyPeriodMinutes) {
        this.maxFlightDutyPeriodMinutes = maxFlightDutyPeriodMinutes;
    }

    public boolean isLicenseValid() {
        return licenseValid;
    }

    public void setLicenseValid(boolean licenseValid) {
        this.licenseValid = licenseValid;
    }

    public boolean isMedicalValid() {
        return medicalValid;
    }

    public void setMedicalValid(boolean medicalValid) {
        this.medicalValid = medicalValid;
    }

    public boolean isTypeRatingValid() {
        return typeRatingValid;
    }

    public void setTypeRatingValid(boolean typeRatingValid) {
        this.typeRatingValid = typeRatingValid;
    }

    public List<String> getViolations() {
        return violations;
    }

    public void setViolations(List<String> violations) {
        this.violations = violations;
    }
}
