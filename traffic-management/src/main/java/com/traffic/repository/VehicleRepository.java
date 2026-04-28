package com.traffic.repository;

import com.traffic.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// ═══════════════════════════════════════════════════════════════════════
//  REPOSITORY (Spring Data JPA generates the implementation)
// ═══════════════════════════════════════════════════════════════════════
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);
    boolean           existsByRegistrationNumber(String registrationNumber);
    List<Vehicle>     findByOwnerNameContainingIgnoreCase(String ownerName);

    @Query("SELECT v FROM Vehicle v WHERE v.isActive = true ORDER BY v.registeredAt DESC")
    List<Vehicle> findAllActive();

    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.isActive = true")
    long countActive();

    // ── Priority vehicle queries ───────────────────────────────────────
    @Query("""
           SELECT v FROM Vehicle v
           WHERE v.isActive = true AND v.isPriorityVehicle = true
           ORDER BY v.registeredAt DESC
           LIMIT 1
           """)
    Optional<Vehicle> findLatestPriorityVehicle();

    @Query("""
           SELECT v FROM Vehicle v
           WHERE v.isActive = true AND v.isPriorityVehicle = true
           ORDER BY v.registeredAt DESC
           """)
    List<Vehicle> findAllPriorityVehicles();
}
