package com.traffic.controller;

import com.traffic.dto.SpeedCheckRequest;
import com.traffic.dto.SpeedCheckResponse;
import com.traffic.dto.TrafficStatusResponse;
import com.traffic.model.FineCalculator;
import com.traffic.model.SlabFineCalculator;
import com.traffic.model.TrafficState;
import com.traffic.model.Vehicle;
import com.traffic.service.IVehicleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

// ═══════════════════════════════════════════════════════════════════════
//  TRAFFIC CONTROLLER  /traffic/**
// ═══════════════════════════════════════════════════════════════════════
@RestController
@RequestMapping("/traffic")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class TrafficController {

    private static final Logger LOG = Logger.getLogger("TrafficController");
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TrafficState    state;
    private final IVehicleService vehicleService;
    private final FineCalculator  fineCalculator;   // POLYMORPHISM: same interface

    public TrafficController(TrafficState state, IVehicleService vehicleService) {
        this.state          = state;
        this.vehicleService = vehicleService;
        this.fineCalculator = new SlabFineCalculator(state.baseFine);
    }

    // GET /traffic/status
    @GetMapping("/status")
    public ResponseEntity<TrafficStatusResponse> getStatus() {
        TrafficStatusResponse r = new TrafficStatusResponse();
        r.signal           = state.currentSignal.name();
        r.timer            = Math.max(state.currentTimer, 0);
        r.signalDuration   = state.getDurationFor(state.currentSignal);
        r.priorityMode     = state.priorityMode;
        r.pedestrianActive = state.pedestrianActive;
        r.pedestrianTime   = state.pedestrianCountdown;
        r.autoChange       = false;
        r.message          = "OK";
        return ResponseEntity.ok(r);
    }

    // POST /traffic/change
    @PostMapping("/change")
    public ResponseEntity<TrafficStatusResponse> changeSignal() {
        state.advanceSignal();
        LOG.info("Manual signal change → " + state.currentSignal);
        TrafficStatusResponse r = new TrafficStatusResponse();
        r.signal         = state.currentSignal.name();
        r.timer          = state.currentTimer;
        r.signalDuration = state.getDurationFor(state.currentSignal);
        r.priorityMode   = state.priorityMode;
        r.message        = "Signal changed to " + state.currentSignal;
        return ResponseEntity.ok(r);
    }

    // POST /traffic/priority  — manual button trigger (unchanged behaviour)
    @PostMapping("/priority")
    public ResponseEntity<TrafficStatusResponse> priorityManual() {
        state.activatePriorityGreen();
        TrafficStatusResponse r = new TrafficStatusResponse();
        r.signal       = "GREEN";
        r.timer        = 30;
        r.priorityMode = true;
        r.message      = "Manual priority override — signal GREEN for 30 s.";
        return ResponseEntity.ok(r);
    }

    /**
     * POST /traffic/priority/db
     *
     * Queries PostgreSQL for the most-recently registered priority vehicle,
     * logs its vehicle type in the system log, and forces the signal to GREEN
     * for exactly 30 seconds.
     *
     * OOP highlights:
     *  • DB concern delegated to IVehicleService (separation of concerns)
     *  • State mutation delegated to TrafficState.activatePriorityGreen()
     *  • Controller stays thin — no business logic here
     */
    @PostMapping("/priority/db")
    public ResponseEntity<TrafficStatusResponse> priorityFromDb() {
        Optional<Vehicle> opt = vehicleService.getLatestPriorityVehicle();

        if (opt.isEmpty()) {
            TrafficStatusResponse r = new TrafficStatusResponse();
            r.signal  = state.currentSignal.name();
            r.timer   = state.currentTimer;
            r.message = "No priority vehicle found in database.";
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(r);
        }

        Vehicle pv = opt.get();
        state.activatePriorityGreen();

        String logMsg = "PRIORITY DB TRIGGER — Vehicle type: [" + pv.getVehicleType() + "]"
                      + " | Plate: " + pv.getNumberPlate()
                      + " | Driver: " + pv.getDriverName()
                      + " | Phone: " + pv.getPhoneNumber()
                      + " | Signal → GREEN for 30 s";
        LOG.info(logMsg);

        TrafficStatusResponse r = new TrafficStatusResponse();
        r.signal              = "GREEN";
        r.timer               = 30;
        r.priorityMode        = true;
        r.priorityVehicleType = pv.getVehicleType();
        r.message             = logMsg;
        return ResponseEntity.ok(r);
    }

    // POST /traffic/speed
    @PostMapping("/speed")
    public ResponseEntity<SpeedCheckResponse> checkSpeed(@RequestBody SpeedCheckRequest req) {
        double limit     = req.speedLimit > 0 ? req.speedLimit : state.defaultSpeedLimit;
        String vehicleId = (req.vehicleId != null && !req.vehicleId.isBlank())
                           ? req.vehicleId.toUpperCase().trim() : "UNKNOWN";
        boolean violation = req.speed > limit;
        int     fine      = fineCalculator.computeFine(req.speed, limit, false);
        String  now       = LocalDateTime.now().format(FMT);

        SpeedCheckResponse resp = buildSpeedResponse(vehicleId, req.speed, limit, violation, fine, now);
        enrichSpeedResponseFromDb(resp, vehicleId);

        if (violation) {
            state.violationCount.incrementAndGet();
            writeViolationToCSV(vehicleId, req.speed, limit, fine, now);
        }
        return ResponseEntity.ok(resp);
    }

    // POST /traffic/pedestrian
    @PostMapping("/pedestrian")
    public ResponseEntity<TrafficStatusResponse> pedestrianCrossing() {
        state.currentSignal       = TrafficState.Signal.RED;
        state.pedestrianActive    = true;
        state.pedestrianCountdown = state.pedestrianDuration;
        state.currentTimer        = state.pedestrianDuration;
        state.priorityMode        = false;
        state.pedestrianCount.incrementAndGet();

        TrafficStatusResponse r = new TrafficStatusResponse();
        r.signal           = "RED";
        r.timer            = state.pedestrianDuration;
        r.signalDuration   = state.pedestrianDuration;
        r.pedestrianActive = true;
        r.pedestrianTime   = state.pedestrianDuration;
        r.message          = "Pedestrian crossing active — traffic halted for "
                           + state.pedestrianDuration + " s.";
        return ResponseEntity.ok(r);
    }

    // GET /traffic/stats
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("violations",          state.violationCount.get());
        stats.put("priorityEvents",      state.priorityCount.get());
        stats.put("pedestrianCrossings", state.pedestrianCount.get());
        stats.put("currentSignal",       state.currentSignal.name());
        stats.put("serverTime",          LocalDateTime.now().format(FMT));
        try   { stats.put("registeredVehicles", vehicleService.countActive()); }
        catch (Exception e) { stats.put("registeredVehicles", "N/A"); }
        return ResponseEntity.ok(stats);
    }

    // POST /traffic/speed-limit  — update the active speed limit for the zone
    @PostMapping("/speed-limit")
    public ResponseEntity<Map<String, Object>> setSpeedLimit(@RequestBody Map<String, Object> body) {
        Object val = body.get("speedLimit");
        if (val == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "speedLimit is required."));
        }
        double newLimit;
        try { newLimit = Double.parseDouble(val.toString()); }
        catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("message", "speedLimit must be a number."));
        }
        if (newLimit < 10 || newLimit > 200) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", "speedLimit must be between 10 and 200 km/h."));
        }
        state.defaultSpeedLimit = (int) newLimit;
        LOG.info("Speed limit updated → " + (int) newLimit + " km/h");
        return ResponseEntity.ok(Map.of(
            "message",    "Speed limit updated to " + (int) newLimit + " km/h.",
            "speedLimit", (int) newLimit
        ));
    }

    // ── Private helpers ────────────────────────────────────────────────

    private SpeedCheckResponse buildSpeedResponse(String vehicleId, double speed,
            double limit, boolean violation, int fine, String now) {
        SpeedCheckResponse r = new SpeedCheckResponse();
        r.vehicleId  = vehicleId;
        r.speed      = speed;
        r.speedLimit = limit;
        r.violation  = violation;
        r.fine       = fine;
        r.timestamp  = now;
        r.message    = violation
                ? String.format("Speed violation! %.0f km/h in %.0f zone. Fine: ₹%d",
                                speed, limit, fine)
                : "Speed within limit. No fine.";
        return r;
    }

    private void enrichSpeedResponseFromDb(SpeedCheckResponse resp, String vehicleId) {
        try {
            vehicleService.findByRegistration(vehicleId).ifPresentOrElse(
                v -> {
                    resp.ownerName        = v.getOwnerName();
                    resp.vehicleType      = v.getVehicleType();
                    resp.vehicleRegistered= true;
                    resp.insuranceExpired = v.isInsuranceExpired();
                },
                () -> resp.vehicleRegistered = false
            );
        } catch (Exception e) {
            LOG.warning("DB lookup failed for " + vehicleId + ": " + e.getMessage());
        }
    }

    private void writeViolationToCSV(String vehicleId, double speed,
                                     double limit, int fine, String ts) {
        Path file      = Paths.get(state.csvPath);
        boolean exists = Files.exists(file);
        try (BufferedWriter w = Files.newBufferedWriter(
                file, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (!exists) { w.write("timestamp,vehicle_id,speed_kmh,speed_limit_kmh,excess_kmh,fine_inr"); w.newLine(); }
            w.write(String.format("%s,%s,%.1f,%.1f,%.1f,%d",
                    ts, vehicleId, speed, limit, speed - limit, fine));
            w.newLine();
        } catch (IOException e) {
            LOG.severe("CSV write failed: " + e.getMessage());
        }
    }
}
