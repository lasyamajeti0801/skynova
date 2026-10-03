package com.airline.maintenance.dto;

import com.airline.maintenance.enums.MaintenanceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CloseMaintenanceLogRequest {

    @NotNull(message = "Resolution status is required")
    private MaintenanceStatus status;

    @NotBlank(message = "Licensed engineer certification name/ID is required")
    private String certifiedByEngineer;

    @NotBlank(message = "Action taken explanation is required")
    private String actionTaken;

    public CloseMaintenanceLogRequest() {
    }

    public CloseMaintenanceLogRequest(MaintenanceStatus status, String certifiedByEngineer, String actionTaken) {
        this.status = status;
        this.certifiedByEngineer = certifiedByEngineer;
        this.actionTaken = actionTaken;
    }

    public MaintenanceStatus getStatus() {
        return status;
    }

    public void setStatus(MaintenanceStatus status) {
        this.status = status;
    }

    public String getCertifiedByEngineer() {
        return certifiedByEngineer;
    }

    public void setCertifiedByEngineer(String certifiedByEngineer) {
        this.certifiedByEngineer = certifiedByEngineer;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }
}
