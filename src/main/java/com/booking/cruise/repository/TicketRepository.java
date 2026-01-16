//Repository: TicketRepository.java
 
package com.booking.cruise.repository;
 
import com.booking.cruise.entity.SupportTicket;
import com.booking.cruise.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
 
public interface TicketRepository extends JpaRepository<SupportTicket, Long> {
	
List<SupportTicket> findByUser(User user); // For the passenger to see their own tickets
}