package com.booking.cruise.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.booking.cruise.entity.Itinerary;

public interface ItineraryRepository extends JpaRepository<Itinerary, Integer> {
    List<Itinerary> findByCruise_Id(Integer cruiseId);
}
