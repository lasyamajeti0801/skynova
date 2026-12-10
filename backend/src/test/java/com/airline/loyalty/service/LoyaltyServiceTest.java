package com.airline.loyalty.service;

import com.airline.aircraft.enums.CabinClass;
import com.airline.audit.service.AuditService;
import com.airline.booking.entity.Booking;
import com.airline.booking.repository.BookingRepository;
import com.airline.flight.entity.Flight;
import com.airline.flight.entity.Route;
import com.airline.flight.repository.FlightRepository;
import com.airline.loyalty.dto.AccrueFlightMilesRequest;
import com.airline.loyalty.dto.AwardRedemptionDto;
import com.airline.loyalty.dto.LoyaltyAccountDto;
import com.airline.loyalty.dto.RedeemAwardRequest;
import com.airline.loyalty.dto.TransferPointsRequest;
import com.airline.loyalty.entity.AwardRedemption;
import com.airline.loyalty.entity.LoyaltyAccount;
import com.airline.loyalty.entity.MileageTransaction;
import com.airline.loyalty.enums.LoyaltyTier;
import com.airline.loyalty.enums.RewardType;
import com.airline.loyalty.repository.AwardRedemptionRepository;
import com.airline.loyalty.repository.LoyaltyAccountRepository;
import com.airline.loyalty.repository.LoyaltyTierBenefitRepository;
import com.airline.loyalty.repository.MileageTransactionRepository;
import com.airline.loyalty.service.impl.LoyaltyServiceImpl;
import com.airline.user.entity.User;
import com.airline.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoyaltyServiceTest {

    @Mock
    private LoyaltyAccountRepository accountRepository;
    @Mock
    private LoyaltyTierBenefitRepository benefitRepository;
    @Mock
    private MileageTransactionRepository transactionRepository;
    @Mock
    private AwardRedemptionRepository redemptionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private FlightRepository flightRepository;
    @Mock
    private AuditService auditService;

    private LoyaltyService loyaltyService;

    private User user;
    private LoyaltyAccount account;

    @BeforeEach
    void setUp() {
        loyaltyService = new LoyaltyServiceImpl(
                accountRepository,
                benefitRepository,
                transactionRepository,
                redemptionRepository,
                userRepository,
                bookingRepository,
                flightRepository,
                auditService
        );

        user = new User();
        user.setId(10L);
        user.setEmail("traveler@skyhigh.com");

        account = new LoyaltyAccount(user, "SH-88492041", LoyaltyTier.GOLD, 50000);
        account.setId(1L);
    }

    @Test
    @DisplayName("Should successfully enroll new user with 1000 welcome points")
    void testGetOrCreateAccount_NewUser() {
        when(accountRepository.findByUserId(10L)).thenReturn(Optional.empty());
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(accountRepository.save(any(LoyaltyAccount.class))).thenAnswer(inv -> {
            LoyaltyAccount a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        LoyaltyAccountDto result = loyaltyService.getOrCreateAccount(10L);

        assertNotNull(result);
        assertEquals(1000L, result.getPointsBalance());
        assertEquals(LoyaltyTier.BRONZE, result.getTier());
        assertTrue(result.getAccountNumber().startsWith("SH-"));
        verify(accountRepository).save(any(LoyaltyAccount.class));
    }

    @Test
    @DisplayName("Should accurately accrue flight miles with business cabin multiplier and gold elite bonus")
    void testAccrueMiles_BusinessClassWithGoldBonus() {
        Route route = new Route();
        route.setDistanceKm(4000);

        Flight flight = new Flight();
        flight.setId(100L);
        flight.setFlightNumber("SF101");
        flight.setRoute(route);

        Booking booking = new Booking();
        booking.setId(50L);

        when(accountRepository.findByUserId(10L)).thenReturn(Optional.of(account));
        when(flightRepository.findById(100L)).thenReturn(Optional.of(flight));
        when(bookingRepository.findById(50L)).thenReturn(Optional.of(booking));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(LoyaltyAccount.class))).thenAnswer(inv -> inv.getArgument(0));

        // 4000 km * 1.75 business = 7000 base miles
        // Gold bonus = 7000 * 50% = 3500 bonus miles
        // Total earned = 10,500 miles
        AccrueFlightMilesRequest request = new AccrueFlightMilesRequest(50L, 100L, CabinClass.BUSINESS);

        LoyaltyAccountDto result = loyaltyService.accrueMiles(10L, request);

        assertNotNull(result);
        assertEquals(50000 + 10500, result.getPointsBalance());
        verify(accountRepository).save(account);
    }

    @Test
    @DisplayName("Should successfully redeem points for cabin upgrade award")
    void testRedeemAward_CabinUpgrade() {
        when(accountRepository.findByUserId(10L)).thenReturn(Optional.of(account));
        when(redemptionRepository.save(any(AwardRedemption.class))).thenAnswer(inv -> {
            AwardRedemption r = inv.getArgument(0);
            r.setId(99L);
            return r;
        });

        // Cabin upgrade to business costs 25,000 pts
        RedeemAwardRequest request = new RedeemAwardRequest(RewardType.CABIN_UPGRADE_BUSINESS);

        AwardRedemptionDto result = loyaltyService.redeemAward(10L, request);

        assertNotNull(result);
        assertTrue(result.getRedemptionCode().startsWith("AWD-"));
        assertEquals(25000L, result.getPointsSpent());
        assertEquals(25000L, account.getPointsBalance()); // 50,000 - 25,000
    }

    @Test
    @DisplayName("Should transfer points between accounts")
    void testTransferPoints_Success() {
        LoyaltyAccount recipient = new LoyaltyAccount(new User(), "SH-12345678", LoyaltyTier.BRONZE, 2000);
        recipient.setId(2L);

        when(accountRepository.findByUserId(10L)).thenReturn(Optional.of(account));
        when(accountRepository.findByAccountNumber("SH-12345678")).thenReturn(Optional.of(recipient));

        TransferPointsRequest request = new TransferPointsRequest("SH-12345678", 5000L);

        loyaltyService.transferPoints(10L, request);

        assertEquals(45000L, account.getPointsBalance());
        assertEquals(7000L, recipient.getPointsBalance());
        verify(accountRepository).save(account);
        verify(accountRepository).save(recipient);
    }
}
