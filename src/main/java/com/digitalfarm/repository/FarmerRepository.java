package com.digitalfarm.repository;

import com.digitalfarm.entity.Farmer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Farmer} records.
 */
@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {

    List<Farmer> findAllByOrderByIdDesc();

    List<Farmer> findByFullNameContainingIgnoreCaseOrMobileNumberContainingIgnoreCaseOrderByIdDesc(
            String fullName,
            String mobileNumber);

    Optional<Farmer> findByMobileNumber(String mobileNumber);
}
