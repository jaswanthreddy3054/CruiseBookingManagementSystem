package com.booking.cruise.repository;
 
import com.booking.cruise.entity.CabinReservation;
import com.booking.cruise.entity.ReservationStatus;
import com.booking.cruise.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
 
import java.util.List;
 
@Repository
public interface ReservationRepository extends JpaRepository<CabinReservation, Integer> {
    
    List<CabinReservation> findByCustomer(User customer);
    
    // 1. Used by viewPendingBookings (Returns everything)
    List<CabinReservation> findByStatus(ReservationStatus status);
 
    // 2. FIXED: Added for showAdminDashboard (Supports Pagination)
    Page<CabinReservation> findByStatus(ReservationStatus status, Pageable pageable);
 
    @Query("SELECT COALESCE(SUM(p.paymentAmount), 0) FROM Payment p JOIN p.reservation r WHERE r.status = :status")
    Double calculateTotalRevenue(@Param("status") ReservationStatus status);
    
    @Query("SELECT COUNT(r) FROM CabinReservation r WHERE r.status = :status")
    long countConfirmedBookings(@Param("status") ReservationStatus status);
}