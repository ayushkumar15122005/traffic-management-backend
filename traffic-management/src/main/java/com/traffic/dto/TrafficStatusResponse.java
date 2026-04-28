package com.traffic.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Outbound: traffic signal responses */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TrafficStatusResponse {
    public String  signal;
    public int     timer;
    public int     signalDuration;
    public boolean priorityMode;
    public boolean pedestrianActive;
    public int     pedestrianTime;
    public boolean autoChange;
    public String  priorityVehicleType;  // vehicle type from DB priority lookup
    public String  message;
}
