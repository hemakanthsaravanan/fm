package com.digitalfarm.service;

import com.digitalfarm.entity.Farmer;
import com.digitalfarm.repository.FarmerRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Farmer Management (Module 1).
 */
@Service
@Transactional
public class FarmerService {

    private final FarmerRepository farmerRepository;

    public FarmerService(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    @Transactional(readOnly = true)
    public List<Farmer> getAllFarmers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return farmerRepository.findAllByOrderByIdDesc();
        }
        String term = keyword.trim();
        return farmerRepository.findByFullNameContainingIgnoreCaseOrMobileNumberContainingIgnoreCaseOrderByIdDesc(
                term, term);
    }

    @Transactional(readOnly = true)
    public Farmer getFarmerById(Long id) {
        return farmerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found with ID: " + id));
    }

    public Farmer saveFarmer(Farmer farmer) {
        normalizeFarmerFields(farmer);

        Optional<Farmer> existingByMobile = farmerRepository.findByMobileNumber(farmer.getMobileNumber());
        if (existingByMobile.isPresent()
                && (farmer.getId() == null || !existingByMobile.get().getId().equals(farmer.getId()))) {
            throw new IllegalArgumentException(
                    "A farmer with mobile number " + farmer.getMobileNumber() + " is already registered.");
        }

        if (farmer.getRegistrationDate() == null) {
            farmer.setRegistrationDate(LocalDate.now());
        }

        return farmerRepository.save(farmer);
    }

    public void deleteFarmer(Long id) {
        if (!farmerRepository.existsById(id)) {
            throw new IllegalArgumentException("Farmer not found with ID: " + id);
        }
        farmerRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countFarmers() {
        return farmerRepository.count();
    }

    private void normalizeFarmerFields(Farmer farmer) {
        if (farmer.getFullName() != null) {
            farmer.setFullName(farmer.getFullName().trim());
        }
        if (farmer.getMobileNumber() != null) {
            farmer.setMobileNumber(farmer.getMobileNumber().trim());
        }
        if (farmer.getEmail() != null) {
            String trimmedEmail = farmer.getEmail().trim();
            farmer.setEmail(trimmedEmail.isEmpty() ? null : trimmedEmail);
        }
        if (farmer.getAddress() != null) {
            farmer.setAddress(farmer.getAddress().trim());
        }
        if (farmer.getVillage() != null) {
            farmer.setVillage(farmer.getVillage().trim());
        }
        if (farmer.getDistrict() != null) {
            farmer.setDistrict(farmer.getDistrict().trim());
        }
        if (farmer.getState() != null) {
            farmer.setState(farmer.getState().trim());
        }
        if (farmer.getPinCode() != null) {
            farmer.setPinCode(farmer.getPinCode().trim());
        }
    }
}
