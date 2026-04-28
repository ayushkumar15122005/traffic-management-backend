package com.traffic.dto;

/** Inbound: POST /traffic/speed */
public class SpeedCheckRequest {
    public String vehicleId;
    public double speed;
    public double speedLimit;
}
