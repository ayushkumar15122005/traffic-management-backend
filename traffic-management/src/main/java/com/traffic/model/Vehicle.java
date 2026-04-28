package com.traffic.model;

import jakarta.persistence.*;
import java.time.LocalDate;

// ═══════════════════════════════════════════════════════════════════════
//  ENTITY — Vehicle  (inherits id + registeredAt from BaseEntity)
//
//  OOP — ENCAPSULATION:
//   • All fields are private
//   • Controlled through public getters/setters
//   • normalise() helper centralises string sanitisation
//   • isInsuranceExpired() encapsulates date-comparison logic
// ═══════════════════════════════════════════════════════════════════════
@Entity
@Table(name = "vehicles")
public class Vehicle extends BaseEntity {

    // ── Identification ─────────────────────────────────────────────────
    @Column(name = "registration_number", nullable = false, unique = true, length = 20)
    private String registrationNumber;

    @Column(name = "number_plate", length = 20)
    private String numberPlate;

    // ── Owner / Driver ─────────────────────────────────────────────────
    @Column(name = "owner_name", nullable = false, length = 100)
    private String ownerName;

    @Column(name = "driver_name", nullable = false, length = 100)
    private String driverName;

    @Column(name = "phone_number", length = 15)
    private String phoneNumber;

    // ── Vehicle details ────────────────────────────────────────────────
    // Types: BIKE | CAR | TRUCK | BUS | AUTO | AMBULANCE | POLICE | FIRE
    @Column(name = "vehicle_type", nullable = false, length = 20)
    private String vehicleType;

    @Column(name = "make", length = 50)
    private String make;

    @Column(name = "model", length = 50)
    private String model;

    @Column(name = "color", length = 30)
    private String color;

    @Column(name = "year_of_manufacture")
    private Integer yearOfManufacture;

    @Column(name = "insurance_valid_until")
    private LocalDate insuranceValidUntil;

    // ── Priority & speed enforcement ───────────────────────────────────
    @Column(name = "is_priority_vehicle", nullable = false)
    private boolean isPriorityVehicle = false;

    /** Speed (km/h) recorded at registration time. */
    @Column(name = "speed")
    private Double speed;

    /** Fine (INR) calculated and persisted at registration time. */
    @Column(name = "fine")
    private Integer fine = 0;

    // ── Status ─────────────────────────────────────────────────────────
    @Column(name = "is_active")
    private Boolean isActive = true;

    // ── Getters & Setters (ENCAPSULATION) ─────────────────────────────
    public String  getRegistrationNumber()             { return registrationNumber; }
    public void    setRegistrationNumber(String v)     { registrationNumber = normalise(v); }
    public String  getNumberPlate()                    { return numberPlate; }
    public void    setNumberPlate(String v)            { numberPlate = normalise(v); }
    public String  getOwnerName()                      { return ownerName; }
    public void    setOwnerName(String v)              { ownerName = trim(v); }
    public String  getDriverName()                     { return driverName; }
    public void    setDriverName(String v)             { driverName = trim(v); }
    public String  getPhoneNumber()                    { return phoneNumber; }
    public void    setPhoneNumber(String v)            { phoneNumber = v; }
    public String  getVehicleType()                    { return vehicleType; }
    public void    setVehicleType(String v)            { vehicleType = v != null ? v.toUpperCase() : null; }
    public String  getMake()                           { return make; }
    public void    setMake(String v)                   { make = v; }
    public String  getModel()                          { return model; }
    public void    setModel(String v)                  { model = v; }
    public String  getColor()                          { return color; }
    public void    setColor(String v)                  { color = v; }
    public Integer getYearOfManufacture()              { return yearOfManufacture; }
    public void    setYearOfManufacture(Integer v)     { yearOfManufacture = v; }
    public LocalDate getInsuranceValidUntil()          { return insuranceValidUntil; }
    public void    setInsuranceValidUntil(LocalDate v) { insuranceValidUntil = v; }
    public boolean isIsPriorityVehicle()               { return isPriorityVehicle; }
    public void    setIsPriorityVehicle(boolean v)     { isPriorityVehicle = v; }
    public Double  getSpeed()                          { return speed; }
    public void    setSpeed(Double v)                  { speed = v; }
    public Integer getFine()                           { return fine; }
    public void    setFine(Integer v)                  { fine = v != null ? v : 0; }
    public Boolean getIsActive()                       { return isActive; }
    public void    setIsActive(Boolean v)              { isActive = v; }

    /** Encapsulated business logic — is insurance currently lapsed? */
    public boolean isInsuranceExpired() {
        return insuranceValidUntil != null && insuranceValidUntil.isBefore(LocalDate.now());
    }

    // ── Private helpers ────────────────────────────────────────────────
    private static String normalise(String s) { return s != null ? s.toUpperCase().trim() : null; }
    private static String trim(String s)      { return s != null ? s.trim() : null; }
}
