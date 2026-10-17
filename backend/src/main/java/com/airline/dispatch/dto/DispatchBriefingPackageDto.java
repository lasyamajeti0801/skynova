package com.airline.dispatch.dto;

import java.util.List;

public class DispatchBriefingPackageDto {

    private OperationalFlightPlanDto flightPlan;
    private AviationWeatherReportDto originWeather;
    private AviationWeatherReportDto destinationWeather;
    private AviationWeatherReportDto alternateWeather;
    private List<NotamAdvisoryDto> activeNotams;

    public DispatchBriefingPackageDto() {
    }

    public DispatchBriefingPackageDto(OperationalFlightPlanDto flightPlan,
                                      AviationWeatherReportDto originWeather,
                                      AviationWeatherReportDto destinationWeather,
                                      AviationWeatherReportDto alternateWeather,
                                      List<NotamAdvisoryDto> activeNotams) {
        this.flightPlan = flightPlan;
        this.originWeather = originWeather;
        this.destinationWeather = destinationWeather;
        this.alternateWeather = alternateWeather;
        this.activeNotams = activeNotams;
    }

    public OperationalFlightPlanDto getFlightPlan() {
        return flightPlan;
    }

    public void setFlightPlan(OperationalFlightPlanDto flightPlan) {
        this.flightPlan = flightPlan;
    }

    public AviationWeatherReportDto getOriginWeather() {
        return originWeather;
    }

    public void setOriginWeather(AviationWeatherReportDto originWeather) {
        this.originWeather = originWeather;
    }

    public AviationWeatherReportDto getDestinationWeather() {
        return destinationWeather;
    }

    public void setDestinationWeather(AviationWeatherReportDto destinationWeather) {
        this.destinationWeather = destinationWeather;
    }

    public AviationWeatherReportDto getAlternateWeather() {
        return alternateWeather;
    }

    public void setAlternateWeather(AviationWeatherReportDto alternateWeather) {
        this.alternateWeather = alternateWeather;
    }

    public List<NotamAdvisoryDto> getActiveNotams() {
        return activeNotams;
    }

    public void setActiveNotams(List<NotamAdvisoryDto> activeNotams) {
        this.activeNotams = activeNotams;
    }
}
