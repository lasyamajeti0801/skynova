package com.airline.crew.dto;

import com.airline.crew.enums.CrewRole;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class CrewMemberDto {

    private Long id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private CrewRole role;
    private String aircraftTypeRating;
    private String licenseNumber;
    private LocalDate licenseExpiry;
    private LocalDate medicalExpiry;
    private BigDecimal totalFlightHours;
    private Instant lastDutyEnd;
    private boolean active;

    public CrewMemberDto() {
    }

    public CrewMemberDto(Long id, String employeeId, String firstName, String lastName,
                         String email, String phone, CrewRole role, String aircraftTypeRating,
                         String licenseNumber, LocalDate licenseExpiry, LocalDate medicalExpiry,
                         BigDecimal totalFlightHours, Instant lastDutyEnd, boolean active) {
        this.id = id;
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.fullName = firstName + " " + lastName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.aircraftTypeRating = aircraftTypeRating;
        this.licenseNumber = licenseNumber;
        this.licenseExpiry = licenseExpiry;
        this.medicalExpiry = medicalExpiry;
        this.totalFlightHours = totalFlightHours;
        this.lastDutyEnd = lastDutyEnd;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public CrewRole getRole() {
        return role;
    }

    public void setRole(CrewRole role) {
        this.role = role;
    }

    public String getAircraftTypeRating() {
        return aircraftTypeRating;
    }

    public void setAircraftTypeRating(String aircraftTypeRating) {
        this.aircraftTypeRating = aircraftTypeRating;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public LocalDate getLicenseExpiry() {
        return licenseExpiry;
    }

    public void setLicenseExpiry(LocalDate licenseExpiry) {
        this.licenseExpiry = licenseExpiry;
    }

    public LocalDate getMedicalExpiry() {
        return medicalExpiry;
    }

    public void setMedicalExpiry(LocalDate medicalExpiry) {
        this.medicalExpiry = medicalExpiry;
    }

    public BigDecimal getTotalFlightHours() {
        return totalFlightHours;
    }

    public void setTotalFlightHours(BigDecimal totalFlightHours) {
        this.totalFlightHours = totalFlightHours;
    }

    public Instant getLastDutyEnd() {
        return lastDutyEnd;
    }

    public void setLastDutyEnd(Instant lastDutyEnd) {
        this.lastDutyEnd = lastDutyEnd;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
