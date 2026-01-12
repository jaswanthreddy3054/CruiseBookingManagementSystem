package com.booking.cruise.repository;

import com.booking.cruise.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
    
    // This "Magic Method" tells Spring to order results by date (Newest first)
    List<Feedback> findAllByOrderBySubmissionDateDesc();
}