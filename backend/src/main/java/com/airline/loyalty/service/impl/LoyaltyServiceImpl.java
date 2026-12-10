package com.airline.loyalty.service.impl;

import com.airline.aircraft.enums.CabinClass;
import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.exception.BusinessRuleException;
import com.airline.exception.ResourceNotFoundException;
import com.airline.flight.entity.Flight;
import com.airline.flight.repository.FlightRepository;
import com.airline.loyalty.dto.AccrueFlightMilesRequest;
import com.airline.loyalty.dto.AwardRedemptionDto;
import com.airline.loyalty.dto.LoyaltyAccountDto;
import com.airline.loyalty.dto.MileageTransactionDto;
import com.airline.loyalty.dto.RedeemAwardRequest;
import com.airline.loyalty.dto.TierEvaluationResultDto;
import com.airline.loyalty.dto.TransferPointsRequest;
import com.airline.loyalty.entity.AwardRedemption;
import com.airline.loyalty.entity.LoyaltyAccount;
import com.airline.loyalty.entity.LoyaltyTierBenefit;
import com.airline.loyalty.entity.MileageTransaction;
import com.airline.loyalty.enums.LoyaltyTier;
import com.airline.loyalty.enums.RedemptionStatus;
import com.airline.loyalty.enums.TransactionType;
import com.airline.loyalty.repository.AwardRedemptionRepository;
import com.airline.loyalty.repository.LoyaltyAccountRepository;
import com.airline.loyalty.repository.LoyaltyTierBenefitRepository;
import com.airline.loyalty.repository.MileageTransactionRepository;
import com.airline.loyalty.service.LoyaltyService;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class LoyaltyServiceImpl implements LoyaltyService {

    private final LoyaltyAccountRepository accountRepository;
    private final LoyaltyTierBenefitRepository benefitRepository;
    private final MileageTransactionRepository transactionRepository;
    private final AwardRedemptionRepository redemptionRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final AuditService auditService;

    private final SecureRandom random = new SecureRandom();

    public LoyaltyServiceImpl(
            LoyaltyAccountRepository accountRepository,
            LoyaltyTierBenefitRepository benefitRepository,
            MileageTransactionRepository transactionRepository,
            AwardRedemptionRepository redemptionRepository,
            UserRepository userRepository,
            BookingRepository bookingRepository,
            FlightRepository flightRepository,
            AuditService auditService) {
        this.accountRepository = accountRepository;
        this.benefitRepository = benefitRepository;
        this.transactionRepository = transactionRepository;
        this.redemptionRepository = redemptionRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public LoyaltyAccountDto getOrCreateAccount(Long userId) {
        return accountRepository.findByUserId(userId)
                .map(this::toDto)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

                    String accNumber = "SH-" + (10000000 + random.nextInt(90000000));
                    LoyaltyAccount account = new LoyaltyAccount(user, accNumber, LoyaltyTier.BRONZE, 1000);
                    LoyaltyAccount saved = accountRepository.save(account);

                    // Record welcome bonus transaction
                    MileageTransaction welcomeTx = new MileageTransaction(
                            saved, null, null, TransactionType.PURCHASED_POINTS, 1000,
                            "Welcome to SkyHigh Rewards - Enrollment Bonus");
                    transactionRepository.save(welcomeTx);

                    auditService.logAction(
                            "CREATE_LOYALTY_ACCOUNT",
                            "LoyaltyAccount",
                            saved.getId() != null ? saved.getId().toString() : "0",
                            null,
                            "Enrolled user " + user.getEmail() + " into loyalty program as " + accNumber,
                            null,
                            null
                    );

                    return toDto(saved);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public LoyaltyAccountDto getAccountByNumber(String accountNumber) {
        LoyaltyAccount account = accountRepository.findByAccountNumber(accountNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount", "accountNumber", accountNumber));
        return toDto(account);
    }

    @Override
    @Transactional
    public LoyaltyAccountDto accrueMiles(Long userId, AccrueFlightMilesRequest request) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseGet(() -> {
                    getOrCreateAccount(userId);
                    return accountRepository.findByUserId(userId).orElseThrow();
                });

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.getFlightId()));

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", request.getBookingId()));

        int distanceKm = flight.getRoute() != null && flight.getRoute().getDistanceKm() != null
                ? flight.getRoute().getDistanceKm()
                : 3500;

        double cabinMultiplier = switch (request.getCabinClass()) {
            case FIRST -> 2.50;
            case BUSINESS -> 1.75;
            case PREMIUM_ECONOMY -> 1.25;
            case ECONOMY -> 1.00;
        };

        long basePoints = (long) (distanceKm * cabinMultiplier);
        double tierBonusRate = account.getTier().getBonusMultiplier() - 1.00;
        long tierBonusPoints = (long) (basePoints * tierBonusRate);

        // Record flight earn transaction
        MileageTransaction baseTx = new MileageTransaction(
                account, booking, flight, TransactionType.FLIGHT_EARN, basePoints,
                "Flight " + flight.getFlightNumber() + " (" + request.getCabinClass() + ") distance accrual");
        transactionRepository.save(baseTx);

        // Record tier bonus if applicable
        if (tierBonusPoints > 0) {
            MileageTransaction bonusTx = new MileageTransaction(
                    account, booking, flight, TransactionType.TIER_BONUS, tierBonusPoints,
                    account.getTier().getDisplayName() + " Elite Tier Accrual Bonus (" + (int)(tierBonusRate * 100) + "%)");
            transactionRepository.save(bonusTx);
        }

        long totalEarned = basePoints + tierBonusPoints;
        account.setPointsBalance(account.getPointsBalance() + totalEarned);
        account.setLifetimePoints(account.getLifetimePoints() + totalEarned);
        account.setTierQualifyingPoints(account.getTierQualifyingPoints() + basePoints);
        account.setTierQualifyingSectors(account.getTierQualifyingSectors() + 1);

        // Check tier promotion
        evaluateTierStatus(account.getId());

        LoyaltyAccount updated = accountRepository.save(account);

        auditService.logAction(
                "ACCRUE_LOYALTY_MILES",
                "LoyaltyAccount",
                updated.getId().toString(),
                null,
                "Accrued " + totalEarned + " miles for sector " + flight.getFlightNumber(),
                null,
                null
        );

        return toDto(updated);
    }

    @Override
    @Transactional
    public AwardRedemptionDto redeemAward(Long userId, RedeemAwardRequest request) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleException("No loyalty account found for user"));

        long cost = request.getRewardType().getDefaultCostPoints();
        if (account.getPointsBalance() < cost) {
            throw new BusinessRuleException("Insufficient points balance: required " + cost + ", available " + account.getPointsBalance());
        }

        account.setPointsBalance(account.getPointsBalance() - cost);

        String code = "AWD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Instant expiry = Instant.now().plusSeconds(180L * 24 * 3600); // 180 days validity

        AwardRedemption redemption = new AwardRedemption(
                code, account, request.getRewardType(), cost, expiry);
        AwardRedemption savedRedemption = redemptionRepository.save(redemption);

        MileageTransaction redemptionTx = new MileageTransaction(
                account, null, null, TransactionType.AWARD_REDEMPTION, -cost,
                "Redeemed: " + request.getRewardType().getDescription() + " [" + code + "]");
        transactionRepository.save(redemptionTx);

        accountRepository.save(account);

        auditService.logAction(
                "REDEEM_LOYALTY_AWARD",
                "AwardRedemption",
                savedRedemption.getId().toString(),
                null,
                "Redeemed " + request.getRewardType() + " voucher code: " + code,
                null,
                null
        );

        return toDto(savedRedemption);
    }

    @Override
    @Transactional
    public void transferPoints(Long userId, TransferPointsRequest request) {
        LoyaltyAccount sender = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleException("Sender loyalty account not found"));

        if (sender.getPointsBalance() < request.getPoints()) {
            throw new BusinessRuleException("Insufficient points to transfer: requested " + request.getPoints() + ", balance " + sender.getPointsBalance());
        }

        LoyaltyAccount recipient = accountRepository.findByAccountNumber(request.getRecipientAccountNumber().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount", "accountNumber", request.getRecipientAccountNumber()));

        if (sender.getId().equals(recipient.getId())) {
            throw new BusinessRuleException("Cannot transfer points to your own account");
        }

        sender.setPointsBalance(sender.getPointsBalance() - request.getPoints());
        recipient.setPointsBalance(recipient.getPointsBalance() + request.getPoints());

        MileageTransaction senderTx = new MileageTransaction(
                sender, null, null, TransactionType.TRANSFER_OUT, -request.getPoints(),
                "Points transfer sent to " + recipient.getAccountNumber());
        transactionRepository.save(senderTx);

        MileageTransaction recipientTx = new MileageTransaction(
                recipient, null, null, TransactionType.TRANSFER_IN, request.getPoints(),
                "Points transfer received from " + sender.getAccountNumber());
        transactionRepository.save(recipientTx);

        accountRepository.save(sender);
        accountRepository.save(recipient);

        auditService.logAction(
                "TRANSFER_LOYALTY_POINTS",
                "LoyaltyAccount",
                sender.getId().toString(),
                null,
                "Transferred " + request.getPoints() + " points from " + sender.getAccountNumber() + " to " + recipient.getAccountNumber(),
                null,
                null
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MileageTransactionDto> getAccountTransactions(Long userId) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount", "userId", userId));

        return transactionRepository.findByLoyaltyAccountIdOrderByTransactionDateDesc(account.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AwardRedemptionDto> getAccountRedemptions(Long userId) {
        LoyaltyAccount account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount", "userId", userId));

        return redemptionRepository.findByLoyaltyAccountIdOrderByCreatedAtDesc(account.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public TierEvaluationResultDto evaluateTierStatus(Long accountId) {
        LoyaltyAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("LoyaltyAccount", "id", accountId));

        LoyaltyTier oldTier = account.getTier();
        LoyaltyTier newTier = determineTier(account.getTierQualifyingPoints(), account.getTierQualifyingSectors());

        boolean upgraded = newTier.ordinal() > oldTier.ordinal();
        if (upgraded) {
            account.setTier(newTier);
            account.setTierExpiryDate(Instant.now().plusSeconds(365L * 24 * 3600));
            accountRepository.save(account);
        }

        LoyaltyTier nextTier = getNextTier(account.getTier());
        long ptsNeeded = nextTier != null ? Math.max(0, nextTier.getQualifyingPoints() - account.getTierQualifyingPoints()) : 0;
        int sectorsNeeded = nextTier != null ? Math.max(0, nextTier.getQualifyingSectors() - account.getTierQualifyingSectors()) : 0;

        return new TierEvaluationResultDto(
                account.getAccountNumber(),
                oldTier,
                account.getTier(),
                upgraded,
                ptsNeeded,
                sectorsNeeded
        );
    }

    private LoyaltyTier determineTier(long qualifyingPoints, int qualifyingSectors) {
        if (qualifyingPoints >= LoyaltyTier.DIAMOND.getQualifyingPoints() || qualifyingSectors >= LoyaltyTier.DIAMOND.getQualifyingSectors()) {
            return LoyaltyTier.DIAMOND;
        }
        if (qualifyingPoints >= LoyaltyTier.PLATINUM.getQualifyingPoints() || qualifyingSectors >= LoyaltyTier.PLATINUM.getQualifyingSectors()) {
            return LoyaltyTier.PLATINUM;
        }
        if (qualifyingPoints >= LoyaltyTier.GOLD.getQualifyingPoints() || qualifyingSectors >= LoyaltyTier.GOLD.getQualifyingSectors()) {
            return LoyaltyTier.GOLD;
        }
        if (qualifyingPoints >= LoyaltyTier.SILVER.getQualifyingPoints() || qualifyingSectors >= LoyaltyTier.SILVER.getQualifyingSectors()) {
            return LoyaltyTier.SILVER;
        }
        return LoyaltyTier.BRONZE;
    }

    private LoyaltyTier getNextTier(LoyaltyTier current) {
        return switch (current) {
            case BRONZE -> LoyaltyTier.SILVER;
            case SILVER -> LoyaltyTier.GOLD;
            case GOLD -> LoyaltyTier.PLATINUM;
            case PLATINUM -> LoyaltyTier.DIAMOND;
            case DIAMOND -> null;
        };
    }

    private LoyaltyAccountDto toDto(LoyaltyAccount a) {
        LoyaltyTierBenefit benefit = benefitRepository.findByTier(a.getTier()).orElse(null);

        return new LoyaltyAccountDto(
                a.getId(),
                a.getUser() != null ? a.getUser().getId() : null,
                a.getAccountNumber(),
                a.getTier(),
                a.getTier().getDisplayName(),
                a.getPointsBalance(),
                a.getLifetimePoints(),
                a.getTierQualifyingPoints(),
                a.getTierQualifyingSectors(),
                benefit != null ? benefit.getBonusMultiplier() : BigDecimal.valueOf(a.getTier().getBonusMultiplier()),
                benefit != null && benefit.isLoungeAccess(),
                benefit != null && benefit.isPriorityCheckin(),
                benefit != null && benefit.isPriorityBoarding(),
                benefit != null ? benefit.getExtraBaggageKg() : 0,
                benefit != null && benefit.isFreeSeatSelection(),
                a.getTierStartDate(),
                a.getTierExpiryDate()
        );
    }

    private MileageTransactionDto toDto(MileageTransaction t) {
        return new MileageTransactionDto(
                t.getId(),
                t.getLoyaltyAccount().getId(),
                t.getLoyaltyAccount().getAccountNumber(),
                t.getBooking() != null ? t.getBooking().getId() : null,
                t.getFlight() != null ? t.getFlight().getId() : null,
                t.getTransactionType(),
                t.getPoints(),
                t.getDescription(),
                t.getTransactionDate()
        );
    }

    private AwardRedemptionDto toDto(AwardRedemption r) {
        return new AwardRedemptionDto(
                r.getId(),
                r.getRedemptionCode(),
                r.getLoyaltyAccount().getId(),
                r.getLoyaltyAccount().getAccountNumber(),
                r.getRewardType(),
                r.getRewardType().getDescription(),
                r.getPointsSpent(),
                r.getStatus(),
                r.getExpiryDate(),
                r.getUsedAt(),
                r.getCreatedAt()
        );
    }
}
