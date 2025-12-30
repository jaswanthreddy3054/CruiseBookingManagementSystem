package com.booking.cruise.repository;

import com.booking.cruise.entity.CabinReservation;
import com.booking.cruise.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<CabinReservation, Integer> {
    List<CabinReservation> findByCustomer(User user);
    List<CabinReservation> findByStatus(com.booking.cruise.entity.ReservationStatus status);
}