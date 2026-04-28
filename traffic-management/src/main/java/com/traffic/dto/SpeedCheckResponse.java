package com.traffic.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Outbound: speed-check responses */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SpeedCheckResponse {
    public String  vehicleId;
    public double  speed;
    public double  speedLimit;
    public boolean violation;
    public int     fine;
    public String  message;
    public String  timestamp;
    public String  ownerName;
    public String  vehicleType;
    public Boolean vehicleRegistered;
    public Boolean insuranceExpired;
}
