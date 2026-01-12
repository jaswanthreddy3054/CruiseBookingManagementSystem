package com.booking.cruise.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.booking.cruise.entity.Itinerary;
import com.booking.cruise.repository.ItineraryRepository;
import com.booking.cruise.service.ItineraryService;

@Service
public class ItineraryServiceImpl implements ItineraryService {
    @Autowired
    private ItineraryRepository itineraryRepository;

    @Override
    public Itinerary addItinerary(Itinerary itinerary) {
        return itineraryRepository.save(itinerary);
    }

    @Override
    public Itinerary updateItinerary(Itinerary itinerary) {
        return itineraryRepository.save(itinerary);
    }

    @Override
    public List<Itinerary> getItineraryByCruise(Integer cruiseId) {
    return itineraryRepository.findByCruise_Id(cruiseId);
    }

    @Override
    public Itinerary getItineraryById(Integer itineraryId) {
        Optional<Itinerary> opt = itineraryRepository.findById(itineraryId);
        return opt.orElse(null);
    }

    @Override
    public void deleteItinerary(Integer itineraryId) {
        itineraryRepository.deleteById(itineraryId);
    }
}
