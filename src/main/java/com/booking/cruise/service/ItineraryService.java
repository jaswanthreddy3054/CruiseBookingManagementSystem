package com.booking.cruise.service;

import java.util.List;

import com.booking.cruise.entity.Itinerary;

public interface ItineraryService {
    Itinerary addItinerary(Itinerary itinerary);
    Itinerary updateItinerary(Itinerary itinerary);
    List<Itinerary> getItineraryByCruise(Integer cruiseId);
    Itinerary getItineraryById(Integer itineraryId);
    void deleteItinerary(Integer itineraryId);
}
