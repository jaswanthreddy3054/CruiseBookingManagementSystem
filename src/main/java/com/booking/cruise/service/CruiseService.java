package com.booking.cruise.service;

import com.booking.cruise.entity.CruisePackage;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

public interface CruiseService {
    List<CruisePackage> getAllCruises();
    
    CruisePackage getCruiseById(int id);
    
    void saveCruise(CruisePackage cruise);
    
    void deleteCruise(int id);
    
    List<CruisePackage> getAllPackagesSorted(String sort);
    
    // Method for initial creation (using file inside the object)
    void saveCruiseWithImage(CruisePackage cruise) throws IOException;
    
    // Method for updates (using separate MultipartFile from Controller)
    void saveCruiseWithImage(CruisePackage cruise, MultipartFile imageFile) throws IOException;
    
    // Method for updating text data only
    void updateCruiseOnly(CruisePackage cruise);
}