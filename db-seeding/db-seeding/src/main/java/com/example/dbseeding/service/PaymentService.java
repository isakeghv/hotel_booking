package com.example.dbseeding.service;

import com.example.dbseeding.data.bookingData.BookingData;
import com.example.dbseeding.data.paymentData.PaymentData;
import com.example.dbseeding.models.bookingModels.Booking;
import com.example.dbseeding.models.bookingModels.BookingContent;
import com.example.dbseeding.models.paymentModels.Payment;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentService {
    private static final String INSERT_PAYMENT = """
        INSERT INTO payments (payment_id, booking_id, user_id, amount, currency, card_last4, created_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)""";

    private final JdbcTemplate paymentJdbc;

    public PaymentService(@Qualifier("paymentJdbcTemplate") JdbcTemplate paymentJdbc){
        this.paymentJdbc = paymentJdbc;
    }

    private void insertInDb(List<Payment> payments){
        List<Object[]> rows = new ArrayList<>();
        for (Payment p : payments){
            Timestamp createdAt = Timestamp.from(p.createdAt());
            rows.add(new Object[]{p.paymentId(), p.bookingId(), p.userId(), p.amount(), p.currency(), p.cardLastFourDigits(), createdAt});
        }
        paymentJdbc.batchUpdate(INSERT_PAYMENT, rows);
    }

    private List<Payment> createPayments(BookingContent bookings){
        List<Payment> payments = new ArrayList<>();
        for (PaymentData data : PaymentData.values()){
            BookingData bookingData = BookingData.values()[data.ordinal()];
            Booking booking = bookings.bookings().get(bookingData);
            Payment payment = data.with(booking.bookingId(), booking.userId());
            payments.add(payment);
        }
        return payments;
    }

    public List<Payment> getAndInsertPayments(BookingContent bookings){
        List<Payment> payments = createPayments(bookings);
        insertInDb(payments);
        return payments;
    }
}
