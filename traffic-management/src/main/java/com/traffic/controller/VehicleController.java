package com.traffic.controller;

import com.traffic.dto.VehicleRegistrationRequest;
import com.traffic.dto.VehicleResponse;
import com.traffic.model.TrafficState;
import com.traffic.model.Vehicle;
import com.traffic.service.IVehicleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.logging.Logger;

// ═══════════════════════════════════════════════════════════════════════
//  VEHICLE CONTROLLER  /vehicle/**
// ═══════════════════════════════════════════════════════════════════════
@RestController
@RequestMapping("/vehicle")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class VehicleController {

    private static final Logger LOG = Logger.getLogger("VehicleController");

    // Depends on IVehicleService (abstraction) not VehicleService (concrete)
    private final IVehicleService service;
    private final TrafficState    state;

    public VehicleController(IVehicleService service, TrafficState state) {
        this.service = service;
        this.state   = state;
    }

    // POST /vehicle/register
    @PostMapping("/register")
    public ResponseEntity<VehicleResponse> register(@RequestBody VehicleRegistrationRequest req) {
        try {
            validateRegistrationRequest(req);
            Vehicle saved = service.register(req);
            // Increment violations counter if a fine was assessed at registration
            if (saved.getFine() != null && saved.getFine() > 0) {
                state.violationCount.incrementAndGet();
            }
            VehicleResponse resp = VehicleResponse.from(saved);
            resp.message = "Vehicle " + saved.getRegistrationNumber() + " registered."
                         + (saved.getFine() > 0 ? " Fine assessed: ₹" + saved.getFine() + "." : "");
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (IllegalArgumentException e) {
            return errorResponse(e.getMessage(), HttpStatus.CONFLICT);
        } catch (Exception e) {
            LOG.severe("Registration error: " + e.getMessage());
            return errorResponse("Registration failed: " + e.getMessage(),
                                 HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // GET /vehicle/lookup/{regNo}
    @GetMapping("/lookup/{regNo}")
    public ResponseEntity<VehicleResponse> lookup(@PathVariable String regNo) {
        return service.findByRegistration(regNo)
                      .map(v -> { VehicleResponse r = VehicleResponse.from(v);
                                  r.message = "Vehicle found.";
                                  return ResponseEntity.ok(r); })
                      .orElseGet(() -> errorResponse(
                          "Vehicle " + regNo.toUpperCase() + " not found.",
                          HttpStatus.NOT_FOUND));
    }

    // GET /vehicle/search?owner=…  OR  ?type=…
    @GetMapping("/search")
    public ResponseEntity<List<VehicleResponse>> search(
            @RequestParam(required = false) String owner,
            @RequestParam(required = false) String type) {
        List<Vehicle> results = (owner != null && !owner.isBlank())
                ? service.searchByOwner(owner)
                : service.getAllActive();
        if (type != null && !type.isBlank()) {
            final String t = type.toUpperCase();
            results = results.stream().filter(v -> t.equals(v.getVehicleType())).toList();
        }
        return ResponseEntity.ok(results.stream().map(VehicleResponse::from).toList());
    }

    // GET /vehicle/all
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllVehicles() {
        List<Vehicle> vehicles = service.getAllActive();
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("count",    vehicles.size());
        resp.put("vehicles", vehicles.stream().map(VehicleResponse::from).toList());
        return ResponseEntity.ok(resp);
    }

    // GET /vehicle/priority/latest — most-recent priority vehicle from DB
    @GetMapping("/priority/latest")
    public ResponseEntity<VehicleResponse> getLatestPriority() {
        return service.getLatestPriorityVehicle()
                      .map(v -> { VehicleResponse r = VehicleResponse.from(v);
                                  r.message = "Latest priority vehicle fetched from DB.";
                                  return ResponseEntity.ok(r); })
                      .orElseGet(() -> errorResponse(
                          "No priority vehicle found in database.",
                          HttpStatus.NOT_FOUND));
    }

    // GET /vehicle/priority/all — all priority vehicles
    @GetMapping("/priority/all")
    public ResponseEntity<List<VehicleResponse>> getAllPriority() {
        return ResponseEntity.ok(
            service.getAllPriorityVehicles().stream().map(VehicleResponse::from).toList());
    }

    // DELETE /vehicle/deactivate/{regNo}
    @DeleteMapping("/deactivate/{regNo}")
    public ResponseEntity<Map<String, String>> deactivate(@PathVariable String regNo) {
        Map<String, String> resp = new java.util.HashMap<>();
        if (service.deactivate(regNo)) {
            resp.put("message", "Vehicle " + regNo.toUpperCase() + " deactivated.");
            return ResponseEntity.ok(resp);
        }
        resp.put("message", "Vehicle " + regNo.toUpperCase() + " not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resp);
    }

    // ── Validation ─────────────────────────────────────────────────────
    private void validateRegistrationRequest(VehicleRegistrationRequest req) {
        if (isBlank(req.registrationNumber)) throw new IllegalArgumentException("Registration number is required.");
        if (isBlank(req.ownerName))          throw new IllegalArgumentException("Owner name is required.");
        if (isBlank(req.driverName))         throw new IllegalArgumentException("Driver name is required.");
        if (isBlank(req.vehicleType))        throw new IllegalArgumentException("Vehicle type is required.");
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }

    private ResponseEntity<VehicleResponse> errorResponse(String msg, HttpStatus status) {
        VehicleResponse err = new VehicleResponse();
        err.message = msg;
        return ResponseEntity.status(status).body(err);
    }
}
