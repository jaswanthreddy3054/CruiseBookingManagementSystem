package com.booking.cruise.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "CabinReservation")
public class CabinReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer reservationId;

    @ManyToOne
    @JoinColumn(name = "customerId", referencedColumnName = "userId")
    private User customer;

    @ManyToOne
    @JoinColumn(name = "cruiseId", referencedColumnName = "cruise_id")
    private CruisePackage cruise;

    @Enumerated(EnumType.STRING)
    private CabinType cabinType; // Create an Enum: STANDARD, DELUXE, SUITE

    private LocalDate bookingDate;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status; // Create an Enum: CONFIRMED, CANCELLED, PENDING

	public Integer getReservationId() {
		return reservationId;
	}

	public void setReservationId(Integer reservationId) {
		this.reservationId = reservationId;
	}

	public User getCustomer() {
		return customer;
	}

	public void setCustomer(User customer) {
		this.customer = customer;
	}

	public CruisePackage getCruise() {
		return cruise;
	}

	public void setCruise(CruisePackage cruise) {
		this.cruise = cruise;
	}

	public CabinType getCabinType() {
		return cabinType;
	}

	public void setCabinType(CabinType cabinType) {
		this.cabinType = cabinType;
	}

	public LocalDate getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(LocalDate bookingDate) {
		this.bookingDate = bookingDate;
	}

	public ReservationStatus getStatus() {
		return status;
	}

	public void setStatus(ReservationStatus status) {
		this.status = status;
	}

    // Constructors, Getters, and Setters
    
    
}