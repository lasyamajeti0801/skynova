package com.airline.booking.dto;

import com.airline.aircraft.enums.CabinClass;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CreateBookingRequest {

    @NotEmpty(message = "At least one flight leg must be specified")
    private List<Long> flightIds;

    @NotNull(message = "Cabin class is required")
    private CabinClass cabinClass = CabinClass.ECONOMY;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid contact email address")
    private String contactEmail;

    @NotBlank(message = "Contact phone is required")
    private String contactPhone;

    @NotEmpty(message = "At least one passenger must be provided")
    @Valid
    private List<PassengerDto> passengers;

    public CreateBookingRequest() {
    }

    public CreateBookingRequest(List<Long> flightIds, CabinClass cabinClass, String contactEmail,
                                String contactPhone, List<PassengerDto> passengers) {
        this.flightIds = flightIds;
        this.cabinClass = cabinClass != null ? cabinClass : CabinClass.ECONOMY;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.passengers = passengers;
    }

    public List<Long> getFlightIds() {
        return flightIds;
    }

    public void setFlightIds(List<Long> flightIds) {
        this.flightIds = flightIds;
    }

    public CabinClass getCabinClass() {
        return cabinClass;
    }

    public void setCabinClass(CabinClass cabinClass) {
        this.cabinClass = cabinClass;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public List<PassengerDto> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<PassengerDto> passengers) {
        this.passengers = passengers;
    }
}
