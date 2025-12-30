package com.booking.cruise.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "Itinerary")
public class Itinerary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer itineraryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cruiseId", nullable = false)
    private CruisePackage cruise;

    private Integer dayNumber;

    @Column(columnDefinition = "TEXT")
    private String activityDescription;

    // Getters and Setters
    public Integer getItineraryId() { return itineraryId; }
    public void setItineraryId(Integer itineraryId) { this.itineraryId = itineraryId; }

    public CruisePackage getCruise() { return cruise; }
    public void setCruise(CruisePackage cruise) { this.cruise = cruise; }

    public Integer getDayNumber() { return dayNumber; }
    public void setDayNumber(Integer dayNumber) { this.dayNumber = dayNumber; }

    public String getActivityDescription() { return activityDescription; }
    public void setActivityDescription(String activityDescription) { this.activityDescription = activityDescription; }
}
