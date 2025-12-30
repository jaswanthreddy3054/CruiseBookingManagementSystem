package com.booking.cruise.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer paymentId;

    @OneToOne
    @JoinColumn(name = "reservationId")
    private CabinReservation reservation;

    private Double paymentAmount;
    private LocalDate paymentDate;
    private String paymentStatus; // SUCCESS, FAILED, PENDING

    // Getters and Setters
    public Integer getPaymentId() { return paymentId; }
    public void setPaymentId(Integer paymentId) { this.paymentId = paymentId; }
    public CabinReservation getReservation() { return reservation; }
    public void setReservation(CabinReservation reservation) { this.reservation = reservation; }
    public Double getPaymentAmount() { return paymentAmount; }
    public void setPaymentAmount(Double paymentAmount) { this.paymentAmount = paymentAmount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
}