package com.booking.cruise.service;

import com.booking.cruise.entity.CruisePackage;
import com.booking.cruise.repository.CruiseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
public class CruiseServiceImpl implements CruiseService {

    @Autowired
    private CruiseRepository cruiseRepository;

    @Override
    public List<CruisePackage> getAllCruises() {
        return cruiseRepository.findAll();
    }

    @Override
    public CruisePackage getCruiseById(int id) {
        return cruiseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cruise not found: " + id));
    }

    @Override
    public void saveCruise(CruisePackage cruise) {
        cruiseRepository.save(cruise);
    }

    @Override
    public void deleteCruise(int id) {
        cruiseRepository.deleteById(id);
    }

    @Override
    public List<CruisePackage> getAllPackagesSorted(String sort) {
        List<CruisePackage> list = cruiseRepository.findAll();
        if (list.isEmpty()) return list;

        switch (sort != null ? sort : "") {
            case "priceLow":
                list.sort(Comparator.comparingDouble(c -> c.getPrice() != null ? c.getPrice() : 0.0));
                break;
            case "priceHigh":
                list.sort((a, b) -> Double.compare(
                    b.getPrice() != null ? b.getPrice() : 0.0,
                    a.getPrice() != null ? a.getPrice() : 0.0
                ));
                break;
            case "duration":
                list.sort(Comparator.comparingLong(CruisePackage::getDuration));
                break;
            default:
                list.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
        }
        return list;
    }

    @Override
    public void saveCruiseWithImage(CruisePackage cruise) throws IOException {
        MultipartFile imageFile = cruise.getImageFile();
        handleFileUpload(cruise, imageFile);
        cruiseRepository.save(cruise);
    }

    @Override
    public void saveCruiseWithImage(CruisePackage cruise, MultipartFile imageFile) throws IOException {
        handleFileUpload(cruise, imageFile);
        cruiseRepository.save(cruise);
    }

//    @Override
//    public void updateCruiseOnly(CruisePackage cruise) {
//        cruiseRepository.save(cruise);
//    }

    
 // Inside your Service
//    public void updateCruiseOnly(CruisePackage cruise) {
//        // Fetch existing data to keep the image URL
//        CruisePackage existing = cruiseRepository.findById(cruise.getId()).get();
//        cruise.setImageUrl(existing.getImageUrl()); 
//        cruiseRepository.save(cruise);
//    }
    
    
    @Override
    public void updateCruiseOnly(CruisePackage cruise) {
        if (cruise.getId() == null) {
            throw new RuntimeException("Cannot update cruise without an ID");
        }
        // Fetch existing to preserve image URL
        CruisePackage existing = cruiseRepository.findById(cruise.getId())
            .orElseThrow(() -> new RuntimeException("Cruise not found"));
        
        cruise.setImageUrl(existing.getImageUrl()); 
        cruiseRepository.save(cruise);
    }
    
    
    private void handleFileUpload(CruisePackage cruise, MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            String uploadDir = System.getProperty("user.dir");
            
            Path srcPath = Paths.get(uploadDir, "src", "main", "resources", "static", "assets", "images", fileName);
            Path targetPath = Paths.get(uploadDir, "target", "classes", "static", "assets", "images", fileName);

            Files.createDirectories(srcPath.getParent());
            Files.createDirectories(targetPath.getParent());

            byte[] bytes = imageFile.getBytes();
            Files.write(srcPath, bytes);
            Files.write(targetPath, bytes);

            // Path stored with leading slash ensures th:src="@{...}" prepends /cruise correctly
            cruise.setImageUrl("/assets/images/" + fileName);
        }
    }
}