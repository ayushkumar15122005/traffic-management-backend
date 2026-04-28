package com.traffic.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.traffic.model.Vehicle;

import java.time.format.DateTimeFormatter;

/** Outbound: vehicle read responses */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VehicleResponse {
    public Long    id;
    public String  registrationNumber;
    public String  numberPlate;
    public String  ownerName;
    public String  driverName;
    public String  phoneNumber;
    public Boolean isPriorityVehicle;
    public Double  speed;
    public Integer fine;
    public String  vehicleType;
    public String  make;
    public String  model;
    public String  color;
    public Integer yearOfManufacture;
    public String  insuranceValidUntil;
    public Boolean isActive;
    public String  registeredAt;
    public Boolean insuranceExpired;
    public String  message;

    /** OOP — static factory method: entity → DTO, no coupling to persistence. */
    public static VehicleResponse from(Vehicle v) {
        VehicleResponse r   = new VehicleResponse();
        r.id                = v.getId();
        r.registrationNumber= v.getRegistrationNumber();
        r.numberPlate       = v.getNumberPlate();
        r.ownerName         = v.getOwnerName();
        r.driverName        = v.getDriverName();
        r.phoneNumber       = v.getPhoneNumber();
        r.isPriorityVehicle = v.isIsPriorityVehicle();
        r.speed             = v.getSpeed();
        r.fine              = v.getFine();
        r.vehicleType       = v.getVehicleType();
        r.make              = v.getMake();
        r.model             = v.getModel();
        r.color             = v.getColor();
        r.yearOfManufacture = v.getYearOfManufacture();
        r.insuranceValidUntil = v.getInsuranceValidUntil() != null
                                    ? v.getInsuranceValidUntil().toString() : null;
        r.isActive          = v.getIsActive();
        r.registeredAt      = v.getRegisteredAt() != null
                                  ? v.getRegisteredAt().format(
                                      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null;
        r.insuranceExpired  = v.isInsuranceExpired();
        return r;
    }
}
