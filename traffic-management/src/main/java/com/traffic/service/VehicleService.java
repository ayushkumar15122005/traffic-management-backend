package com.traffic.service;

import com.traffic.dto.VehicleRegistrationRequest;
import com.traffic.model.FineCalculator;
import com.traffic.model.SlabFineCalculator;
import com.traffic.model.Vehicle;
import com.traffic.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

// ═══════════════════════════════════════════════════════════════════════
//  SERVICE IMPLEMENTATION
//
//  OOP — ENCAPSULATION:  business rules (fine calculation, entity building)
//                        hidden inside private methods.
//  OOP — POLYMORPHISM:   uses FineCalculator interface; SlabFineCalculator
//                        is injected but could be swapped at construction.
// ═══════════════════════════════════════════════════════════════════════
@Service
public class VehicleService implements IVehicleService {

    private static final Logger LOG = Logger.getLogger("VehicleService");

    private final VehicleRepository repo;
    private final FineCalculator    fineCalculator;
    private final int               speedLimit;

    public VehicleService(VehicleRepository repo,
                          @Value("${traffic.fine.base:500}")  int baseFine,
                          @Value("${traffic.speed.limit:60}") int speedLimit) {
        this.repo           = repo;
        this.fineCalculator = new SlabFineCalculator(baseFine);
        this.speedLimit     = speedLimit;
    }

    /**
     * Registers a vehicle.
     * Fine is computed from speed + isPriorityVehicle and stored immediately.
     */
    @Override
    public Vehicle register(VehicleRegistrationRequest req) {
        String regNo = req.registrationNumber.toUpperCase().trim();
        if (repo.existsByRegistrationNumber(regNo)) {
            throw new IllegalArgumentException("Vehicle " + regNo + " already registered.");
        }
        Vehicle v    = buildVehicle(req, regNo);
        double speed = req.speed != null ? req.speed : 0.0;
        v.setFine(fineCalculator.computeFine(speed, speedLimit, req.isPriorityVehicle));
        Vehicle saved = repo.save(v);
        LOG.info("Registered: " + regNo + " | driver=" + req.driverName
                 + " | priority=" + req.isPriorityVehicle
                 + " | speed=" + speed + " | fine=₹" + saved.getFine());
        return saved;
    }

    @Override
    public Optional<Vehicle> findByRegistration(String regNo)
        { return repo.findByRegistrationNumber(regNo.toUpperCase().trim()); }

    @Override
    public List<Vehicle> searchByOwner(String name)
        { return repo.findByOwnerNameContainingIgnoreCase(name); }

    @Override
    public List<Vehicle> getAllActive()
        { return repo.findAllActive(); }

    @Override
    public boolean deactivate(String regNo) {
        return repo.findByRegistrationNumber(regNo.toUpperCase().trim())
                   .map(v -> { v.setIsActive(false); repo.save(v); return true; })
                   .orElse(false);
    }

    @Override public long              countActive()              { return repo.countActive(); }
    @Override public Optional<Vehicle> getLatestPriorityVehicle(){ return repo.findLatestPriorityVehicle(); }
    @Override public List<Vehicle>     getAllPriorityVehicles()   { return repo.findAllPriorityVehicles(); }

    // ── Private builder — pure mapping, no DB calls ────────────────────
    private Vehicle buildVehicle(VehicleRegistrationRequest req, String regNo) {
        Vehicle v = new Vehicle();
        v.setRegistrationNumber(regNo);
        v.setNumberPlate(req.numberPlate != null ? req.numberPlate : regNo);
        v.setOwnerName(req.ownerName);
        v.setDriverName(req.driverName);
        v.setPhoneNumber(req.phoneNumber);
        v.setVehicleType(req.vehicleType);
        v.setIsPriorityVehicle(req.isPriorityVehicle);
        v.setSpeed(req.speed);
        v.setMake(req.make);
        v.setModel(req.model);
        v.setColor(req.color);
        v.setYearOfManufacture(req.yearOfManufacture);
        v.setIsActive(true);
        v.setRegisteredAt(LocalDateTime.now());
        if (req.insuranceValidUntil != null && !req.insuranceValidUntil.isBlank())
            v.setInsuranceValidUntil(LocalDate.parse(req.insuranceValidUntil));
        return v;
    }
}
