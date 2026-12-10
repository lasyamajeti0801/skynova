package com.airline.booking.service;

import com.airline.booking.dto.BookingDetailDto;
import com.airline.booking.dto.BookingDto;
import com.airline.booking.dto.CreateBookingRequest;
import com.airline.common.dto.PageResponse;
import org.springframework.data.domain.Pageable;

public interface BookingService {

    BookingDto createBooking(CreateBookingRequest request, Long userId);

    BookingDetailDto getBookingByPnr(String pnr);

    PageResponse<BookingDto> getUserBookings(Long userId, Pageable pageable);

    BookingDto confirmBooking(String pnr);

    BookingDto cancelBooking(String pnr, String reason);
}
