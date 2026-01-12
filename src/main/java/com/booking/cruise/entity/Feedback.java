
package com.booking.cruise.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
 
@Entity
@Table(name="feedback")
public class Feedback {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    private String name;
 
    private String email;
 
    @Lob // Used for larger text blocks like the message body
    private String message;
 
    private LocalDateTime submissionDate;
 
    // Default Constructor
    public Feedback() {
        this.submissionDate = LocalDateTime.now();
    }
 
    // Getters and Setters (REQUIRED for JPA and data binding)
    
    public Long getId() {
        return id;
    }
 
    public void setId(Long id) {
        this.id = id;
    }
 
    public String getName() {
        return name;
    }
 
    public void setName(String name) {
        this.name = name;
    }
 
    public String getEmail() {
        return email;
    }
 
    public void setEmail(String email) {
        this.email = email;
    }
 
    public String getMessage() {
        return message;
    }
 
    public void setMessage(String message) {
        this.message = message;
    }
 
    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }
    
    // Setter for submissionDate is usually not needed when set in constructor,
    // but included for completeness.
    public void setSubmissionDate(LocalDateTime submissionDate) {
        this.submissionDate = submissionDate;
    }
}