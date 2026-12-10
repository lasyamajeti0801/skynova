package com.airline.payment.service.impl;

import com.airline.booking.entity.Booking;
import com.airline.exception.ResourceNotFoundException;
import com.airline.payment.dto.InvoiceDto;
import com.airline.payment.entity.Invoice;
import com.airline.payment.entity.Payment;
import com.airline.payment.enums.InvoiceStatus;
import com.airline.payment.repository.InvoiceRepository;
import com.airline.payment.service.InvoiceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private static final AtomicLong INVOICE_SEQUENCE = new AtomicLong(System.currentTimeMillis() % 100000);

    private final InvoiceRepository invoiceRepository;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    @Transactional
    public InvoiceDto generateInvoice(Booking booking, Payment payment, String customerName,
                                      String billingAddress, String taxId, BigDecimal discountAmount) {
        String invoiceNumber = "INV-" + LocalDate.now().getYear() + "-" +
                String.format("%05d", INVOICE_SEQUENCE.incrementAndGet());

        BigDecimal total = payment.getAmount();
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;

        // Proportional tax breakdowns
        BigDecimal fuelSurcharge = total.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal airportTax = new BigDecimal("35.00").multiply(BigDecimal.valueOf(Math.max(1, booking.getPassengers().size())));
        BigDecimal vatAmount = total.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal baseAmount = total.subtract(fuelSurcharge).subtract(airportTax).subtract(vatAmount).max(BigDecimal.ZERO);

        Invoice invoice = new Invoice(
                invoiceNumber,
                booking,
                payment,
                customerName != null ? customerName : booking.getContactEmail(),
                booking.getContactEmail(),
                billingAddress,
                taxId,
                baseAmount,
                fuelSurcharge,
                airportTax,
                vatAmount,
                discount,
                total
        );
        invoice.setInvoiceStatus(InvoiceStatus.PAID);

        Invoice saved = invoiceRepository.save(invoice);
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDto getInvoiceByNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", "invoiceNumber", invoiceNumber));
        return toDto(invoice);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceDto getInvoiceByBookingId(Long bookingId) {
        Invoice invoice = invoiceRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", "bookingId", bookingId));
        return toDto(invoice);
    }

    private InvoiceDto toDto(Invoice inv) {
        return new InvoiceDto(
                inv.getId(),
                inv.getInvoiceNumber(),
                inv.getBooking().getId(),
                inv.getBooking().getPnr(),
                inv.getCustomerName(),
                inv.getCustomerEmail(),
                inv.getBillingAddress(),
                inv.getTaxId(),
                inv.getBaseAmount(),
                inv.getFuelSurcharge(),
                inv.getAirportTax(),
                inv.getVatAmount(),
                inv.getDiscountAmount(),
                inv.getTotalAmount(),
                inv.getInvoiceStatus(),
                inv.getIssuedAt()
        );
    }
}
