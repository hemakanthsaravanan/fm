package com.digitalfarm.service;

import com.digitalfarm.entity.Resource;
import com.digitalfarm.repository.ResourceRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Module 5: Agricultural Resource Management.
 */
@Service
@Transactional
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @Transactional(readOnly = true)
    public List<Resource> getAllResources(String keyword, String category, boolean lowStockOnly) {
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        String cleanCategory = category == null ? "" : category.trim();
        return resourceRepository.findByFilters(cleanKeyword, cleanCategory, lowStockOnly);
    }

    @Transactional(readOnly = true)
    public Resource getResourceById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Resource not found with ID: " + id));
    }

    public Resource saveResource(Resource resource) {
        normalizeFields(resource);

        if (resource.getQuantity() == null || resource.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        if (resource.getMinimumStockLevel() == null) {
            resource.setMinimumStockLevel(new BigDecimal("10.00"));
        } else if (resource.getMinimumStockLevel().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Low-stock threshold cannot be negative.");
        }
        if (resource.getPurchasePrice() == null || resource.getPurchasePrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Purchase price cannot be negative.");
        }
        if (resource.getPurchaseDate() != null && resource.getExpiryDate() != null
                && resource.getExpiryDate().isBefore(resource.getPurchaseDate())) {
            throw new IllegalArgumentException("Expiry date cannot be earlier than purchase date.");
        }

        Optional<Resource> duplicate = resourceRepository.findByResourceNameIgnoreCaseAndResourceCategoryIgnoreCase(
                resource.getResourceName(), resource.getResourceCategory());
        if (duplicate.isPresent()
                && (resource.getId() == null || !duplicate.get().getId().equals(resource.getId()))) {
            throw new IllegalArgumentException(
                    "Resource \"" + resource.getResourceName() + "\" in category \""
                            + resource.getResourceCategory() + "\" is already registered.");
        }

        return resourceRepository.save(resource);
    }

    public Resource updateStock(Long id, BigDecimal newQuantity) {
        if (newQuantity == null || newQuantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        Resource resource = getResourceById(id);
        resource.setQuantity(newQuantity);
        return resourceRepository.save(resource);
    }

    public void deleteResource(Long id) {
        if (!resourceRepository.existsById(id)) {
            throw new IllegalArgumentException("Resource not found with ID: " + id);
        }
        resourceRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countResourceTypes() {
        return resourceRepository.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalAvailableStock() {
        BigDecimal total = resourceRepository.sumTotalAvailableStock();
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public long countLowStockResources() {
        return resourceRepository.countLowStockResources();
    }

    private void normalizeFields(Resource resource) {
        if (resource.getResourceName() != null) {
            resource.setResourceName(resource.getResourceName().trim());
        }
        if (resource.getResourceType() != null) {
            resource.setResourceType(resource.getResourceType().trim());
        }
        if (resource.getUnit() != null) {
            resource.setUnit(resource.getUnit().trim());
        }
        if (resource.getSupplierName() != null) {
            resource.setSupplierName(resource.getSupplierName().trim());
        }
        if (resource.getDescription() != null) {
            String trimmed = resource.getDescription().trim();
            resource.setDescription(trimmed.isEmpty() ? null : trimmed);
        }
    }
}
