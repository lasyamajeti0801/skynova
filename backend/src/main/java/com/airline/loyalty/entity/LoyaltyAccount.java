package com.airline.loyalty.entity;

import com.airline.common.entity.BaseEntity;
import com.airline.loyalty.enums.LoyaltyTier;
import com.airline.user.entity.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "loyalty_accounts")
public class LoyaltyAccount extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(name = "account_number", nullable = false, unique = true, length = 30)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "tier", nullable = false, length = 20)
    private LoyaltyTier tier = LoyaltyTier.BRONZE;

    @Column(name = "points_balance", nullable = false)
    private long pointsBalance = 0;

    @Column(name = "lifetime_points", nullable = false)
    private long lifetimePoints = 0;

    @Column(name = "tier_qualifying_points", nullable = false)
    private long tierQualifyingPoints = 0;

    @Column(name = "tier_qualifying_sectors", nullable = false)
    private int tierQualifyingSectors = 0;

    @Column(name = "tier_start_date")
    private Instant tierStartDate = Instant.now();

    @Column(name = "tier_expiry_date")
    private Instant tierExpiryDate;

    @OneToMany(mappedBy = "loyaltyAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MileageTransaction> transactions = new ArrayList<>();

    @OneToMany(mappedBy = "loyaltyAccount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AwardRedemption> redemptions = new ArrayList<>();

    public LoyaltyAccount() {
    }

    public LoyaltyAccount(User user, String accountNumber, LoyaltyTier tier, long initialPoints) {
        this.user = user;
        this.accountNumber = accountNumber;
        this.tier = tier != null ? tier : LoyaltyTier.BRONZE;
        this.pointsBalance = initialPoints;
        this.lifetimePoints = initialPoints;
        this.tierQualifyingPoints = initialPoints;
        this.tierStartDate = Instant.now();
        this.tierExpiryDate = Instant.now().plusSeconds(365L * 24 * 3600);
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public LoyaltyTier getTier() {
        return tier;
    }

    public void setTier(LoyaltyTier tier) {
        this.tier = tier;
    }

    public long getPointsBalance() {
        return pointsBalance;
    }

    public void setPointsBalance(long pointsBalance) {
        this.pointsBalance = pointsBalance;
    }

    public long getLifetimePoints() {
        return lifetimePoints;
    }

    public void setLifetimePoints(long lifetimePoints) {
        this.lifetimePoints = lifetimePoints;
    }

    public long getTierQualifyingPoints() {
        return tierQualifyingPoints;
    }

    public void setTierQualifyingPoints(long tierQualifyingPoints) {
        this.tierQualifyingPoints = tierQualifyingPoints;
    }

    public int getTierQualifyingSectors() {
        return tierQualifyingSectors;
    }

    public void setTierQualifyingSectors(int tierQualifyingSectors) {
        this.tierQualifyingSectors = tierQualifyingSectors;
    }

    public Instant getTierStartDate() {
        return tierStartDate;
    }

    public void setTierStartDate(Instant tierStartDate) {
        this.tierStartDate = tierStartDate;
    }

    public Instant getTierExpiryDate() {
        return tierExpiryDate;
    }

    public void setTierExpiryDate(Instant tierExpiryDate) {
        this.tierExpiryDate = tierExpiryDate;
    }

    public List<MileageTransaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<MileageTransaction> transactions) {
        this.transactions = transactions;
    }

    public List<AwardRedemption> getRedemptions() {
        return redemptions;
    }

    public void setRedemptions(List<AwardRedemption> redemptions) {
        this.redemptions = redemptions;
    }
}
