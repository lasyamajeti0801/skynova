package com.airline.checkin.dto;

import java.util.List;

public class BoardingManifestDto {

    private Long flightId;
    private String flightNumber;
    private int totalCheckedIn;
    private int totalBoarded;
    private int remainingToBoard;
    private double boardingCompletionRate;
    private List<ManifestPassengerItem> passengers;

    public BoardingManifestDto() {
    }

    public BoardingManifestDto(Long flightId, String flightNumber, int totalCheckedIn,
                               int totalBoarded, int remainingToBoard, double boardingCompletionRate,
                               List<ManifestPassengerItem> passengers) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.totalCheckedIn = totalCheckedIn;
        this.totalBoarded = totalBoarded;
        this.remainingToBoard = remainingToBoard;
        this.boardingCompletionRate = boardingCompletionRate;
        this.passengers = passengers;
    }

    public static class ManifestPassengerItem {
        private Long checkInId;
        private String passengerName;
        private String seatNumber;
        private int sequenceNumber;
        private String checkInStatus;
        private String boardingGroup;

        public ManifestPassengerItem() {
        }

        public ManifestPassengerItem(Long checkInId, String passengerName, String seatNumber,
                                     int sequenceNumber, String checkInStatus, String boardingGroup) {
            this.checkInId = checkInId;
            this.passengerName = passengerName;
            this.seatNumber = seatNumber;
            this.sequenceNumber = sequenceNumber;
            this.checkInStatus = checkInStatus;
            this.boardingGroup = boardingGroup;
        }

        public Long getCheckInId() {
            return checkInId;
        }

        public void setCheckInId(Long checkInId) {
            this.checkInId = checkInId;
        }

        public String getPassengerName() {
            return passengerName;
        }

        public void setPassengerName(String passengerName) {
            this.passengerName = passengerName;
        }

        public String getSeatNumber() {
            return seatNumber;
        }

        public void setSeatNumber(String seatNumber) {
            this.seatNumber = seatNumber;
        }

        public int getSequenceNumber() {
            return sequenceNumber;
        }

        public void setSequenceNumber(int sequenceNumber) {
            this.sequenceNumber = sequenceNumber;
        }

        public String getCheckInStatus() {
            return checkInStatus;
        }

        public void setCheckInStatus(String checkInStatus) {
            this.checkInStatus = checkInStatus;
        }

        public String getBoardingGroup() {
            return boardingGroup;
        }

        public void setBoardingGroup(String boardingGroup) {
            this.boardingGroup = boardingGroup;
        }
    }

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long flightId) {
        this.flightId = flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public int getTotalCheckedIn() {
        return totalCheckedIn;
    }

    public void setTotalCheckedIn(int totalCheckedIn) {
        this.totalCheckedIn = totalCheckedIn;
    }

    public int getTotalBoarded() {
        return totalBoarded;
    }

    public void setTotalBoarded(int totalBoarded) {
        this.totalBoarded = totalBoarded;
    }

    public int getRemainingToBoard() {
        return remainingToBoard;
    }

    public void setRemainingToBoard(int remainingToBoard) {
        this.remainingToBoard = remainingToBoard;
    }

    public double getBoardingCompletionRate() {
        return boardingCompletionRate;
    }

    public void setBoardingCompletionRate(double boardingCompletionRate) {
        this.boardingCompletionRate = boardingCompletionRate;
    }

    public List<ManifestPassengerItem> getPassengers() {
        return passengers;
    }

    public void setPassengers(List<ManifestPassengerItem> passengers) {
        this.passengers = passengers;
    }
}
