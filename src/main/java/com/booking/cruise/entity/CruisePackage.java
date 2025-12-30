// ...existing code...
package com.booking.cruise.entity;


import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;


@Entity
@Table(name = "cruise_package")
public class CruisePackage {
	@Column(name = "description", columnDefinition = "TEXT")
	private String description;
// ...existing code...
	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cruise_id") // CRITICAL: Matches 'cruise_id' in your SQL
    private Integer id;

    @Column(name = "cruise_name") // Matches 'cruise_name' in your SQL
    private String name;
    
    
    private String startPoint;

    public String getStartPoint() {
		return startPoint;
	}

	public void setStartPoint(String startPoint) {
		this.startPoint = startPoint;
	}

	@Column(name = "destination")
    private String destination;

	@Column(name = "duration")
	private Integer duration;

	@Column(name = "price")
	private Double price;

    @Column(name = "status")
    private String status;

    @Column(name = "image_url") // Matches 'image_url' in your SQL
    private String imageUrl;
    
    
    @Transient // Important: This field is NOT in the database
    private MultipartFile imageFile;
    
    
 // Inside your CruisePackage entity class
    @Column(columnDefinition = "TEXT")
    private String itinerary; 

    // Add Getter and Setter
    public String getItinerary() { return itinerary; }
    public void setItinerary(String itinerary) { this.itinerary = itinerary; }

    // ADD THESE GETTERS AND SETTERS FOR THE FILE
    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}
	
	
    
    
}