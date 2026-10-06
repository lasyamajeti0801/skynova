package com.airline.feedback.dto;

import java.math.BigDecimal;

public class AviationNpsSummaryDto {

    private long totalResponses;
    private long promoters; // 9-10
    private long passives;  // 7-8
    private long detractors; // 0-6
    private BigDecimal promoterPercentage;
    private BigDecimal detractorPercentage;
    private BigDecimal netPromoterScore; // -100 to +100

    public AviationNpsSummaryDto() {
    }

    public AviationNpsSummaryDto(long totalResponses, long promoters, long passives,
                                 long detractors, BigDecimal promoterPercentage,
                                 BigDecimal detractorPercentage, BigDecimal netPromoterScore) {
        this.totalResponses = totalResponses;
        this.promoters = promoters;
        this.passives = passives;
        this.detractors = detractors;
        this.promoterPercentage = promoterPercentage;
        this.detractorPercentage = detractorPercentage;
        this.netPromoterScore = netPromoterScore;
    }

    public long getTotalResponses() {
        return totalResponses;
    }

    public void setTotalResponses(long totalResponses) {
        this.totalResponses = totalResponses;
    }

    public long getPromoters() {
        return promoters;
    }

    public void setPromoters(long promoters) {
        this.promoters = promoters;
    }

    public long getPassives() {
        return passives;
    }

    public void setPassives(long passives) {
        this.passives = passives;
    }

    public long getDetractors() {
        return detractors;
    }

    public void setDetractors(long detractors) {
        this.detractors = detractors;
    }

    public BigDecimal getPromoterPercentage() {
        return promoterPercentage;
    }

    public void setPromoterPercentage(BigDecimal promoterPercentage) {
        this.promoterPercentage = promoterPercentage;
    }

    public BigDecimal getDetractorPercentage() {
        return detractorPercentage;
    }

    public void setDetractorPercentage(BigDecimal detractorPercentage) {
        this.detractorPercentage = detractorPercentage;
    }

    public BigDecimal getNetPromoterScore() {
        return netPromoterScore;
    }

    public void setNetPromoterScore(BigDecimal netPromoterScore) {
        this.netPromoterScore = netPromoterScore;
    }
}
