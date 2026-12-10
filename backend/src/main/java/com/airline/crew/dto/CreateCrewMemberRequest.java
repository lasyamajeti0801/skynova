package com.airline.crew.dto;

import com.airline.crew.enums.CrewRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateCrewMemberRequest {

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid corporate email")
    private String email;

    private String phone;

    @NotNull(message = "Crew operational role is required")
    private CrewRole role;

    @NotBlank(message = "Aircraft type rating is required")
    private String aircraftTypeRating;

    @NotBlank(message = "Aviation license number is required")
    private String licenseNumber;

    @NotNull(message = "License expiration date is required")
    private LocalDate licenseExpiry;

    @NotNull(message = "Medical certificate expiration is required")
    private LocalDate medicalExpiry;

    private BigDecimal totalFlightHours = BigDecimal.ZERO;

    public CreateCrewMemberRequest() {
    }

    public CreateCrewMemberRequest(String employeeId, String firstName, String lastName, String email,
                                   String phone, CrewRole role, String aircraftTypeRating,
                                   String licenseNumber, LocalDate licenseExpiry, LocalDate medicalExpiry,
                                   BigDecimal totalFlightHours) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.aircraftTypeRating = aircraftTypeRating;
        this.licenseNumber = licenseNumber;
        this.licenseExpiry = licenseExpiry;
        this.medicalExpiry = medicalExpiry;
        this.totalFlightHours = totalFlightHours != null ? totalFlightHours : BigDecimal.ZERO;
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
}
