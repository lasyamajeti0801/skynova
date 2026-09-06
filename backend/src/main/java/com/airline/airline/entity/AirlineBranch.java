package com.airline.airline.entity;

import com.airline.airport.entity.Airport;
import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Regional airport station or operating hub office for an airline.
 */
@Entity
@Table(
        name = "airline_branches",
        uniqueConstraints = @UniqueConstraint(columnNames = {"airline_id", "airport_id"})
)
public class AirlineBranch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airline_id", nullable = false)
    private Airline airline;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "airport_id", nullable = false)
    private Airport airport;

    @Column(name = "contact_phone", length = 30)
    private String contactPhone;

    @Column(name = "contact_email", length = 120)
    private String contactEmail;

    @Column(name = "station_manager", length = 100)
    private String stationManager;

    public AirlineBranch() {
    }

    public AirlineBranch(Airline airline, Airport airport, String contactPhone, String contactEmail, String stationManager) {
        this.airline = airline;
        this.airport = airport;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.stationManager = stationManager;
    }

    public Airline getAirline() {
        return airline;
    }

    public void setAirline(Airline airline) {
        this.airline = airline;
    }

    public Airport getAirport() {
        return airport;
    }

    public void setAirport(Airport airport) {
        this.airport = airport;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getStationManager() {
        return stationManager;
    }

    public void setStationManager(String stationManager) {
        this.stationManager = stationManager;
    }
}
