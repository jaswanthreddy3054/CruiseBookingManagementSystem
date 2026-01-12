//Entity: SupportTicket.java
 
package com.booking.cruise.entity;
 
import jakarta.persistence.*;
import java.time.LocalDateTime;
 
@Entity
@Table(name = "support_tickets")
public class SupportTicket {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
 
@ManyToOne
@JoinColumn(name = "user_id")
private User user; // Automatically linked
 
private String cruiseName;
private String cabinType;
private String subject;
 
@Column(columnDefinition = "TEXT")
private String description;
 
private String status = "Not Addressed"; // Default status
private LocalDateTime createdAt = LocalDateTime.now();

public Long getId() {
	return id;
}
public void setId(Long id) {
	this.id = id;
}
public User getUser() {
	return user;
}
public void setUser(User user) {
	this.user = user;
}
public String getCruiseName() {
	return cruiseName;
}
public void setCruiseName(String cruiseName) {
	this.cruiseName = cruiseName;
}
public String getCabinType() {
	return cabinType;
}
public void setCabinType(String cabinType) {
	this.cabinType = cabinType;
}
public String getSubject() {
	return subject;
}
public void setSubject(String subject) {
	this.subject = subject;
}
public String getDescription() {
	return description;
}
public void setDescription(String description) {
	this.description = description;
}
public String getStatus() {
	return status;
}
public void setStatus(String status) {
	this.status = status;
}
public LocalDateTime getCreatedAt() {
	return createdAt;
}
public void setCreatedAt(LocalDateTime createdAt) {
	this.createdAt = createdAt;
}
 
// Getters and Setters...
}