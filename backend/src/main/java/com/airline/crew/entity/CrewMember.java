package com.airline.crew.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.crew.enums.CrewRole;
import com.airline.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "crew_members")
public class CrewMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "employee_id", nullable = false, unique = true, length = 30)
    private String employeeId;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 30)
    private CrewRole role = CrewRole.FLIGHT_ATTENDANT;

    @Column(name = "aircraft_type_rating", nullable = false, length = 60)
    private String aircraftTypeRating;

    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;

    @Column(name = "license_expiry", nullable = false)
    private LocalDate licenseExpiry;

    @Column(name = "medical_expiry", nullable = false)
    private LocalDate medicalExpiry;

    @Column(name = "total_flight_hours", nullable = false, precision = 7, scale = 2)
    private BigDecimal totalFlightHours = BigDecimal.ZERO;

    @Column(name = "last_duty_end")
    private Instant lastDutyEnd;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public CrewMember() {
    }

    public CrewMember(String employeeId, String firstName, String lastName, String email, String phone,
                      CrewRole role, String aircraftTypeRating, String licenseNumber,
                      LocalDate licenseExpiry, LocalDate medicalExpiry, BigDecimal totalFlightHours) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.role = role != null ? role : CrewRole.FLIGHT_ATTENDANT;
        this.aircraftTypeRating = aircraftTypeRating;
        this.licenseNumber = licenseNumber;
        this.licenseExpiry = licenseExpiry;
        this.medicalExpiry = medicalExpiry;
        this.totalFlightHours = totalFlightHours != null ? totalFlightHours : BigDecimal.ZERO;
        this.active = true;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
