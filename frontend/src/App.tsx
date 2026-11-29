import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate, useLocation } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Navbar } from './components/common/Navbar';
import { Footer } from './components/common/Footer';
import { HomePage } from './pages/customer/HomePage';
import { LoginPage } from './pages/auth/LoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';
import { ProfilePage } from './pages/customer/ProfilePage';
import { AirportFacilitiesPage } from './pages/admin/AirportFacilitiesPage';
import { FleetManagementPage } from './pages/admin/FleetManagementPage';
import { FlightOperationsPage } from './pages/operations/FlightOperationsPage';
import { RouteManagementPage } from './pages/operations/RouteManagementPage';
import { FlightSearchPage } from './pages/customer/FlightSearchPage';
import { BookingCheckoutPage } from './pages/customer/BookingCheckoutPage';
import { BookingConfirmationPage } from './pages/customer/BookingConfirmationPage';
import { MyBookingsPage } from './pages/customer/MyBookingsPage';
import { PaymentCheckoutPage } from './pages/customer/PaymentCheckoutPage';
import { InvoiceViewPage } from './pages/customer/InvoiceViewPage';
import { WebCheckInPage } from './pages/customer/WebCheckInPage';
import { BoardingPassPage } from './pages/customer/BoardingPassPage';
import { GateScanBoardingPage } from './pages/operations/GateScanBoardingPage';
import { BaggageTrackerPage } from './pages/customer/BaggageTrackerPage';
import { WeightAndBalancePage } from './pages/operations/WeightAndBalancePage';
import { LostLuggageClaimsPage } from './pages/operations/LostLuggageClaimsPage';
import { CrewRosterPage } from './pages/operations/CrewRosterPage';
import { AircraftMaintenancePage } from './pages/operations/AircraftMaintenancePage';
import { NotificationsPage } from './pages/customer/NotificationsPage';
import { CustomerFeedbackPage } from './pages/customer/CustomerFeedbackPage';
import { FlightAlertBroadcastPage } from './pages/operations/FlightAlertBroadcastPage';
import { AnalyticsDashboardPage } from './pages/operations/AnalyticsDashboardPage';
import { LoyaltyProgramPage } from './pages/customer/LoyaltyProgramPage';
import { AwardRedemptionPage } from './pages/customer/AwardRedemptionPage';
import { AncillaryServicesPage } from './pages/customer/AncillaryServicesPage';
import { InFlightDiningWifiPage } from './pages/customer/InFlightDiningWifiPage';
import { AtcGroundRadarPage } from './pages/operations/AtcGroundRadarPage';
import { AirportSlotManagementPage } from './pages/operations/AirportSlotManagementPage';
import { FlightPlanDispatchPage } from './pages/operations/FlightPlanDispatchPage';
import { AviationWeatherBriefingPage } from './pages/operations/AviationWeatherBriefingPage';
import { DutyFreeStorePage } from './pages/customer/DutyFreeStorePage';
import { AirportLoungePassPage } from './pages/customer/AirportLoungePassPage';
import { AirCargoLogisticsPage } from './pages/operations/AirCargoLogisticsPage';
import { RampTurnaroundPage } from './pages/operations/RampTurnaroundPage';
import { PrivateJetCharterPage } from './pages/customer/PrivateJetCharterPage';
import { SustainabilitySafPage } from './pages/operations/SustainabilitySafPage';
import { AerodromeGuidancePage } from './pages/operations/AerodromeGuidancePage';
import { TerminalProceduresNavPage } from './pages/operations/TerminalProceduresNavPage';
import { BaggageReconciliationSystemPage } from './pages/operations/BaggageReconciliationSystemPage';
import { AircraftTechnicalLogPage } from './pages/operations/AircraftTechnicalLogPage';
import { LoadingSpinner } from './components/common/LoadingSpinner';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
      staleTime: 5 * 60 * 1000,
    },
  },
});

const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { isAuthenticated, isLoading } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <LoadingSpinner size="lg" text="Authenticating session..." />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return <>{children}</>;
};

export const App: React.FC = () => {
  return (
    <QueryClientProvider client={queryClient}>
      <AuthProvider>
        <Router>
          <div className="flex flex-col min-h-screen">
            <Navbar />
            <main className="flex-grow">
              <Routes>
                {/* Public Traveler Routes */}
                <Route path="/" element={<HomePage />} />
                <Route path="/search" element={<FlightSearchPage />} />
                <Route path="/checkout" element={<BookingCheckoutPage />} />
                <Route path="/payment/:bookingId" element={<PaymentCheckoutPage />} />
                <Route path="/invoice/:invoiceNumber" element={<InvoiceViewPage />} />
                <Route path="/checkin" element={<WebCheckInPage />} />
                <Route path="/boarding-pass/:pnr" element={<BoardingPassPage />} />
                <Route path="/baggage-tracker" element={<BaggageTrackerPage />} />
                <Route path="/notifications" element={<NotificationsPage />} />
                <Route path="/feedback" element={<CustomerFeedbackPage />} />
                <Route path="/loyalty" element={<LoyaltyProgramPage />} />
                <Route path="/loyalty/redeem" element={<AwardRedemptionPage />} />
                <Route path="/services/ancillaries" element={<AncillaryServicesPage />} />
                <Route path="/services/dining-wifi" element={<InFlightDiningWifiPage />} />
                <Route path="/retail/duty-free" element={<DutyFreeStorePage />} />
                <Route path="/retail/lounges" element={<AirportLoungePassPage />} />
                <Route path="/booking/confirmation/:pnr" element={<BookingConfirmationPage />} />
                <Route path="/my-bookings" element={<MyBookingsPage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />

                {/* Protected Traveler Routes */}
                <Route
                  path="/profile"
                  element={
                    <ProtectedRoute>
                      <ProfilePage />
                    </ProtectedRoute>
                  }
                />

                {/* Operations & Admin Routes */}
                <Route
                  path="/admin/airports"
                  element={
                    <ProtectedRoute>
                      <AirportFacilitiesPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/admin/fleet"
                  element={
                    <ProtectedRoute>
                      <FleetManagementPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/admin/dashboard"
                  element={
                    <ProtectedRoute>
                      <AirportFacilitiesPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/flights"
                  element={
                    <ProtectedRoute>
                      <FlightOperationsPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/routes"
                  element={
                    <ProtectedRoute>
                      <RouteManagementPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/gate-scan"
                  element={
                    <ProtectedRoute>
                      <GateScanBoardingPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/weight-balance"
                  element={
                    <ProtectedRoute>
                      <WeightAndBalancePage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/lost-luggage"
                  element={
                    <ProtectedRoute>
                      <LostLuggageClaimsPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/crew-roster"
                  element={
                    <ProtectedRoute>
                      <CrewRosterPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/maintenance"
                  element={
                    <ProtectedRoute>
                      <AircraftMaintenancePage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/alerts"
                  element={
                    <ProtectedRoute>
                      <FlightAlertBroadcastPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/analytics"
                  element={
                    <ProtectedRoute>
                      <AnalyticsDashboardPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/atc-radar"
                  element={
                    <ProtectedRoute>
                      <AtcGroundRadarPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/slots"
                  element={
                    <ProtectedRoute>
                      <AirportSlotManagementPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/dispatch"
                  element={
                    <ProtectedRoute>
                      <FlightPlanDispatchPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/weather-notams"
                  element={
                    <ProtectedRoute>
                      <AviationWeatherBriefingPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/cargo"
                  element={
                    <ProtectedRoute>
                      <AirCargoLogisticsPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/ramp"
                  element={
                    <ProtectedRoute>
                      <RampTurnaroundPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/charter"
                  element={<PrivateJetCharterPage />}
                />
                <Route
                  path="/ops/sustainability"
                  element={
                    <ProtectedRoute>
                      <SustainabilitySafPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/aerodrome-guidance"
                  element={
                    <ProtectedRoute>
                      <AerodromeGuidancePage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/procedures"
                  element={
                    <ProtectedRoute>
                      <TerminalProceduresNavPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/brs"
                  element={
                    <ProtectedRoute>
                      <BaggageReconciliationSystemPage />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="/ops/tech-log"
                  element={
                    <ProtectedRoute>
                      <AircraftTechnicalLogPage />
                    </ProtectedRoute>
                  }
                />

                {/* Fallback */}
                <Route path="*" element={<Navigate to="/" replace />} />
              </Routes>
            </main>
            <Footer />
          </div>
        </Router>
      </AuthProvider>
    </QueryClientProvider>
  );
};

export default App;
