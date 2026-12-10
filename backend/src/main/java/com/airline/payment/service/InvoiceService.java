package com.airline.payment.service;

import com.airline.booking.entity.Booking;
import com.airline.payment.dto.InvoiceDto;
import com.airline.payment.entity.Payment;

import java.math.BigDecimal;

public interface InvoiceService {

    InvoiceDto generateInvoice(Booking booking, Payment payment, String customerName,
                               String billingAddress, String taxId, BigDecimal discountAmount);

    InvoiceDto getInvoiceByNumber(String invoiceNumber);

    InvoiceDto getInvoiceByBookingId(Long bookingId);
}
