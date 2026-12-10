export interface CustomerReview {
  id: number;
  bookingId: number;
  pnr: string;
  flightId: number;
  flightNumber: string;
  userId?: number;
  passengerName: string;
  overallRating: number;
  cleanlinessRating: number;
  crewServiceRating: number;
  punctualityRating: number;
  cateringRating: number;
  npsScore: number;
  reviewTitle?: string;
  comment?: string;
  verifiedFlight: boolean;
  createdAt: string;
}

export interface SubmitReviewRequest {
  bookingId: number;
  flightId: number;
  passengerName: string;
  overallRating: number;
  cleanlinessRating: number;
  crewServiceRating: number;
  punctualityRating: number;
  cateringRating: number;
  npsScore: number;
  reviewTitle?: string;
  comment?: string;
}

export interface FlightRatingSummary {
  flightId: number;
  flightNumber: string;
  totalReviews: number;
  averageOverallRating: number;
  averageCleanliness: number;
  averageCrewService: number;
  averagePunctuality: number;
  averageCatering: number;
}

export interface AviationNpsSummary {
  totalResponses: number;
  promoters: number;
  passives: number;
  detractors: number;
  promoterPercentage: number;
  detractorPercentage: number;
  netPromoterScore: number;
}
