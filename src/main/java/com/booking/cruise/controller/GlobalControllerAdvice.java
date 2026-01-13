package com.booking.cruise.controller;

import org.apache.catalina.connector.ClientAbortException;
// IMPORT THIS
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger logger = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    
    

    // 2. CRITICAL FIX: IGNORE VIDEO INTERRUPTIONS
    // This prevents the "IllegalStateException: getOutputStream()" error
    @ExceptionHandler(ClientAbortException.class)
    public void handleClientAbortException() {
        // Do nothing. Browser stopped downloading video. Normal behavior.
    }

    // 3. Handle File Size Errors
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSizeException(MaxUploadSizeExceededException exc, Model model) {
        model.addAttribute("errorMessage", "File is too large! Limit is 5MB.");
        return "error"; 
    }

    // 4. Handle Other Errors
    @ExceptionHandler(Exception.class)
    public String handleGlobalException(Exception ex, HttpServletRequest request, Model model) {
        logger.error("Error at " + request.getRequestURL() + ": " + ex.getMessage());
        model.addAttribute("errorMessage", "Error: " + ex.getMessage());
        return "error";
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidationErrors(MethodArgumentNotValidException ex, Model model) {
        model.addAttribute("org.springframework.validation.BindingResult.user", ex.getBindingResult());
        model.addAttribute("user", ex.getBindingResult().getTarget());
        return "register"; 
    }
}