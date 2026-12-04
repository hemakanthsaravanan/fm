package com.digitalfarm.repository;

import com.digitalfarm.entity.Farm;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Farm} records.
 */
@Repository
public interface FarmRepository extends JpaRepository<Farm, Long> {

    @EntityGraph(attributePaths = {"farmer"})
    List<Farm> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"farmer"})
    List<Farm> findByFarmNameContainingIgnoreCaseOrFarmer_FullNameContainingIgnoreCaseOrderByIdDesc(
            String farmName,
            String farmerName);

    @EntityGraph(attributePaths = {"farmer"})
    Optional<Farm> findWithFarmerById(Long id);

    Optional<Farm> findByFarmNameIgnoreCaseAndFarmer_Id(String farmName, Long farmerId);

    boolean existsByFarmer_Id(Long farmerId);

    List<Farm> findByFarmer_IdOrderByFarmNameAsc(Long farmerId);
}
