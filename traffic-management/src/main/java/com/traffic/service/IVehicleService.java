package com.traffic.service;

import com.traffic.dto.VehicleRegistrationRequest;
import com.traffic.model.Vehicle;

import java.util.List;
import java.util.Optional;

// ═══════════════════════════════════════════════════════════════════════
//  OOP — ABSTRACTION: IVehicleService interface
//  Controllers depend on this contract, not on the concrete class.
//  This makes the service swappable and unit-testable.
// ═══════════════════════════════════════════════════════════════════════
public interface IVehicleService {
    Vehicle           register(VehicleRegistrationRequest req);
    Optional<Vehicle> findByRegistration(String regNo);
    List<Vehicle>     searchByOwner(String name);
    List<Vehicle>     getAllActive();
    boolean           deactivate(String regNo);
    long              countActive();
    Optional<Vehicle> getLatestPriorityVehicle();
    List<Vehicle>     getAllPriorityVehicles();
}
