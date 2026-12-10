package com.airline.loyalty.dto;

import com.airline.loyalty.enums.RewardType;
import jakarta.validation.constraints.NotNull;

public class RedeemAwardRequest {

    @NotNull(message = "Reward type is required")
    private RewardType rewardType;

    public RedeemAwardRequest() {
    }

    public RedeemAwardRequest(RewardType rewardType) {
        this.rewardType = rewardType;
    }

    public RewardType getRewardType() {
        return rewardType;
    }

    public void setRewardType(RewardType rewardType) {
        this.rewardType = rewardType;
    }
}
