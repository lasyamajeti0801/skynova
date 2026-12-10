package com.airline.loyalty.entity;

import com.airline.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "family_pool_members",
        uniqueConstraints = @UniqueConstraint(columnNames = {"head_account_id", "member_account_id"})
)
public class FamilyPoolMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "head_account_id", nullable = false)
    private LoyaltyAccount headAccount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_account_id", nullable = false)
    private LoyaltyAccount memberAccount;

    @Column(name = "relationship", nullable = false, length = 50)
    private String relationship;

    @Column(name = "contribution_percentage", nullable = false)
    private int contributionPercentage = 100;

    public FamilyPoolMember() {
    }

    public FamilyPoolMember(LoyaltyAccount headAccount, LoyaltyAccount memberAccount, String relationship, int contributionPercentage) {
        this.headAccount = headAccount;
        this.memberAccount = memberAccount;
        this.relationship = relationship;
        this.contributionPercentage = contributionPercentage;
    }

    public LoyaltyAccount getHeadAccount() {
        return headAccount;
    }

    public void setHeadAccount(LoyaltyAccount headAccount) {
        this.headAccount = headAccount;
    }

    public LoyaltyAccount getMemberAccount() {
        return memberAccount;
    }

    public void setMemberAccount(LoyaltyAccount memberAccount) {
        this.memberAccount = memberAccount;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public int getContributionPercentage() {
        return contributionPercentage;
    }

    public void setContributionPercentage(int contributionPercentage) {
        this.contributionPercentage = contributionPercentage;
    }
}
