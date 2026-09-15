package com.airline.flight.dto;

public class UpdateTurnaroundRequest {

    private Boolean cleaningCompleted;
    private Boolean refuelingCompleted;
    private Boolean cateringCompleted;
    private Boolean baggageLoaded;
    private Boolean boardingCommenced;
    private String notes;

    public UpdateTurnaroundRequest() {
    }

    public Boolean getCleaningCompleted() {
        return cleaningCompleted;
    }

    public void setCleaningCompleted(Boolean cleaningCompleted) {
        this.cleaningCompleted = cleaningCompleted;
    }

    public Boolean getRefuelingCompleted() {
        return refuelingCompleted;
    }

    public void setRefuelingCompleted(Boolean refuelingCompleted) {
        this.refuelingCompleted = refuelingCompleted;
    }

    public Boolean getCateringCompleted() {
        return cateringCompleted;
    }

    public void setCateringCompleted(Boolean cateringCompleted) {
        this.cateringCompleted = cateringCompleted;
    }

    public Boolean getBaggageLoaded() {
        return baggageLoaded;
    }

    public void setBaggageLoaded(Boolean baggageLoaded) {
        this.baggageLoaded = baggageLoaded;
    }

    public Boolean getBoardingCommenced() {
        return boardingCommenced;
    }

    public void setBoardingCommenced(Boolean boardingCommenced) {
        this.boardingCommenced = boardingCommenced;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
