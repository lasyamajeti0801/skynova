import React, { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { feedbackApi } from '../../api/feedbackApi';
import {
  Star,
  MessageSquare,
  CheckCircle,
  AlertCircle,
  ThumbsUp,
  Sparkles
} from 'lucide-react';

export const CustomerFeedbackPage: React.FC = () => {
  const [bookingId, setBookingId] = useState<number>(1);
  const [flightId, setFlightId] = useState<number>(1);
  const [passengerName, setPassengerName] = useState('Alex Taylor');
  const [overallRating, setOverallRating] = useState<number>(5);
  const [cleanlinessRating, setCleanlinessRating] = useState<number>(5);
  const [crewServiceRating, setCrewServiceRating] = useState<number>(5);
  const [punctualityRating, setPunctualityRating] = useState<number>(5);
  const [cateringRating, setCateringRating] = useState<number>(5);
  const [npsScore, setNpsScore] = useState<number>(10);
  const [reviewTitle, setReviewTitle] = useState('');
  const [comment, setComment] = useState('');
  const [submitted, setSubmitted] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const reviewMutation = useMutation({
    mutationFn: () =>
      feedbackApi.submitReview({
        bookingId,
        flightId,
        passengerName,
        overallRating,
        cleanlinessRating,
        crewServiceRating,
        punctualityRating,
        cateringRating,
        npsScore,
        reviewTitle,
        comment,
      }),
    onSuccess: () => {
      setSubmitted(true);
      setErrorMessage(null);
    },
    onError: (err: any) => {
      setErrorMessage(err.response?.data?.message || 'Failed to submit review.');
    },
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    reviewMutation.mutate();
  };

  const renderStars = (rating: number, setRating: (val: number) => void) => {
    return (
      <div className="flex space-x-1.5">
        {[1, 2, 3, 4, 5].map((star) => (
          <button
            type="button"
            key={star}
            onClick={() => setRating(star)}
            className="p-1 text-slate-300 hover:text-amber-400 transition"
          >
            <Star
              className={`w-5 h-5 ${
                star <= rating ? 'text-amber-400 fill-amber-400' : 'text-slate-200'
              }`}
            />
          </button>
        ))}
      </div>
    );
  };

  return (
    <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-black text-slate-900 flex items-center space-x-2">
          <MessageSquare className="w-6 h-6 text-sky-600" />
          <span>Post-Flight Passenger Review & NPS Rating</span>
        </h1>
        <p className="text-xs text-slate-500 mt-1">
          Share your in-flight travel experience to help us improve safety, catering, and service quality.
        </p>
      </div>

      {submitted ? (
        <div className="bg-white rounded-3xl p-10 text-center border border-slate-200 shadow-sm space-y-4">
          <div className="w-14 h-14 bg-emerald-50 rounded-full flex items-center justify-center mx-auto text-emerald-600">
            <CheckCircle className="w-8 h-8" />
          </div>
          <h2 className="text-xl font-black text-slate-900">Thank you for your valuable feedback!</h2>
          <p className="text-xs text-slate-600 max-w-md mx-auto">
            Your verified review and Net Promoter Score have been recorded in our flight operations analytics dashboard.
          </p>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="bg-white rounded-3xl p-6 sm:p-8 border border-slate-200 shadow-sm space-y-6">
          {errorMessage && (
            <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs font-semibold flex items-center space-x-2">
              <AlertCircle className="w-4 h-4 flex-shrink-0" />
              <span>{errorMessage}</span>
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div>
              <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Booking ID
              </label>
              <input
                type="number"
                min={1}
                required
                value={bookingId}
                onChange={(e) => setBookingId(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
              />
            </div>

            <div>
              <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Flight ID
              </label>
              <input
                type="number"
                min={1}
                required
                value={flightId}
                onChange={(e) => setFlightId(Number(e.target.value))}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
              />
            </div>

            <div>
              <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Passenger Name
              </label>
              <input
                type="text"
                required
                value={passengerName}
                onChange={(e) => setPassengerName(e.target.value)}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
              />
            </div>
          </div>

          {/* Subcategory Star Ratings */}
          <div className="space-y-4 pt-4 border-t border-slate-100">
            <h3 className="text-xs font-bold uppercase tracking-wider text-slate-400">
              Rate Service Categories
            </h3>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="flex justify-between items-center p-3 bg-slate-50 rounded-2xl">
                <span className="text-xs font-bold text-slate-800">Overall Satisfaction</span>
                {renderStars(overallRating, setOverallRating)}
              </div>

              <div className="flex justify-between items-center p-3 bg-slate-50 rounded-2xl">
                <span className="text-xs font-bold text-slate-800">Cabin Cleanliness</span>
                {renderStars(cleanlinessRating, setCleanlinessRating)}
              </div>

              <div className="flex justify-between items-center p-3 bg-slate-50 rounded-2xl">
                <span className="text-xs font-bold text-slate-800">Cabin Crew Hospitality</span>
                {renderStars(crewServiceRating, setCrewServiceRating)}
              </div>

              <div className="flex justify-between items-center p-3 bg-slate-50 rounded-2xl">
                <span className="text-xs font-bold text-slate-800">Flight Punctuality</span>
                {renderStars(punctualityRating, setPunctualityRating)}
              </div>

              <div className="flex justify-between items-center p-3 bg-slate-50 rounded-2xl sm:col-span-2">
                <span className="text-xs font-bold text-slate-800">Food, Beverage & Catering</span>
                {renderStars(cateringRating, setCateringRating)}
              </div>
            </div>
          </div>

          {/* Net Promoter Score Slider (0 to 10) */}
          <div className="space-y-3 pt-4 border-t border-slate-100">
            <div className="flex justify-between items-center">
              <label className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                <ThumbsUp className="w-4 h-4 text-sky-500" />
                <span>How likely are you to recommend us to friends & colleagues?</span>
              </label>
              <span className="font-mono text-base font-black text-sky-600 bg-sky-50 px-3 py-1 rounded-xl">
                {npsScore} / 10
              </span>
            </div>

            <div className="flex items-center space-x-1">
              {[0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((num) => (
                <button
                  type="button"
                  key={num}
                  onClick={() => setNpsScore(num)}
                  className={`flex-1 py-2 text-xs font-mono font-black rounded-lg transition ${
                    npsScore === num
                      ? num >= 9
                        ? 'bg-emerald-600 text-white shadow-sm'
                        : num >= 7
                        ? 'bg-amber-500 text-white shadow-sm'
                        : 'bg-rose-500 text-white shadow-sm'
                      : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                  }`}
                >
                  {num}
                </button>
              ))}
            </div>

            <div className="flex justify-between text-[10px] text-slate-400 font-semibold px-1">
              <span>0 - Not at all likely</span>
              <span>10 - Extremely likely</span>
            </div>
          </div>

          {/* Review Title & Comments */}
          <div className="space-y-4 pt-4 border-t border-slate-100">
            <div>
              <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Review Headline
              </label>
              <input
                type="text"
                required
                value={reviewTitle}
                onChange={(e) => setReviewTitle(e.target.value)}
                placeholder="e.g. Excellent Dreamliner flight, very punctual"
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-bold outline-none focus:border-sky-500"
              />
            </div>

            <div>
              <label className="block text-[11px] font-bold uppercase tracking-wider text-slate-500 mb-1">
                Traveler Feedback Comments
              </label>
              <textarea
                required
                rows={3}
                value={comment}
                onChange={(e) => setComment(e.target.value)}
                placeholder="Tell us what you enjoyed most or where we can improve..."
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium outline-none focus:border-sky-500"
              />
            </div>
          </div>

          <div className="flex justify-end pt-2">
            <button
              type="submit"
              disabled={reviewMutation.isPending}
              className="px-6 py-2.5 bg-sky-600 hover:bg-sky-500 text-white rounded-xl text-xs font-bold transition flex items-center space-x-1.5 shadow-sm"
            >
              <Sparkles className="w-4 h-4" />
              <span>{reviewMutation.isPending ? 'Submitting Feedback...' : 'Submit Passenger Review'}</span>
            </button>
          </div>
        </form>
      )}
    </div>
  );
};
