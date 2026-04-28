package com.traffic.dto;

/** Inbound: POST /vehicle/register */
public class VehicleRegistrationRequest {
    public String  registrationNumber;
    public String  numberPlate;
    public String  ownerName;
    public String  driverName;           // driver name
    public String  phoneNumber;          // contact number
    public boolean isPriorityVehicle;    // priority flag
    public Double  speed;                // km/h at registration time
    public String  vehicleType;
    public String  make;
    public String  model;
    public String  color;
    public Integer yearOfManufacture;
    public String  insuranceValidUntil;  // ISO yyyy-MM-dd
}
