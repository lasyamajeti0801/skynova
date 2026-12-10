package com.airline.loyalty.service;

import com.airline.loyalty.dto.AccrueFlightMilesRequest;
import com.airline.loyalty.dto.AwardRedemptionDto;
import com.airline.loyalty.dto.LoyaltyAccountDto;
import com.airline.loyalty.dto.MileageTransactionDto;
import com.airline.loyalty.dto.RedeemAwardRequest;
import com.airline.loyalty.dto.TierEvaluationResultDto;
import com.airline.loyalty.dto.TransferPointsRequest;

import java.util.List;

public interface LoyaltyService {

    LoyaltyAccountDto getOrCreateAccount(Long userId);

    LoyaltyAccountDto getAccountByNumber(String accountNumber);

    LoyaltyAccountDto accrueMiles(Long userId, AccrueFlightMilesRequest request);

    AwardRedemptionDto redeemAward(Long userId, RedeemAwardRequest request);

    void transferPoints(Long userId, TransferPointsRequest request);

    List<MileageTransactionDto> getAccountTransactions(Long userId);

    List<AwardRedemptionDto> getAccountRedemptions(Long userId);

    TierEvaluationResultDto evaluateTierStatus(Long accountId);
}
