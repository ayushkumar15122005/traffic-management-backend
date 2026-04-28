package com.traffic.model;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

// ═══════════════════════════════════════════════════════════════════════
//  TRAFFIC STATE  — singleton component
//
//  OOP — ENCAPSULATION:
//   • Signal transitions are in advanceSignal()
//   • Priority override is in activatePriorityGreen() — callers never
//     manipulate state fields directly
// ═══════════════════════════════════════════════════════════════════════
@Component
public class TrafficState {

    public enum Signal { GREEN, YELLOW, RED }

    @Value("${traffic.green.duration:30}")       public int greenDuration;
    @Value("${traffic.yellow.duration:5}")       public int yellowDuration;
    @Value("${traffic.red.duration:25}")         public int redDuration;
    @Value("${traffic.pedestrian.duration:15}")  public int pedestrianDuration;
    @Value("${traffic.speed.limit:60}")          public volatile int defaultSpeedLimit;
    @Value("${traffic.fine.base:500}")           public int baseFine;
    @Value("${traffic.csv.path:violations.csv}") public String csvPath;

    public volatile Signal  currentSignal       = Signal.GREEN;
    public volatile int     currentTimer        = 30;
    public volatile boolean priorityMode        = false;
    public volatile boolean pedestrianActive    = false;
    public volatile int     pedestrianCountdown = 0;

    public final AtomicInteger violationCount  = new AtomicInteger(0);
    public final AtomicInteger priorityCount   = new AtomicInteger(0);
    public final AtomicInteger pedestrianCount = new AtomicInteger(0);

    public int getDurationFor(Signal s) {
        return switch (s) {
            case GREEN  -> greenDuration;
            case YELLOW -> yellowDuration;
            case RED    -> redDuration;
        };
    }

    /** Advance cycle: GREEN → YELLOW → RED → GREEN. */
    public void advanceSignal() {
        currentSignal = switch (currentSignal) {
            case GREEN  -> Signal.YELLOW;
            case YELLOW -> Signal.RED;
            case RED    -> Signal.GREEN;
        };
        currentTimer = getDurationFor(currentSignal);
        priorityMode = false;
    }

    /**
     * Override signal to GREEN for exactly 30 seconds.
     * Called whenever a priority vehicle is detected (manual or from DB).
     */
    public void activatePriorityGreen() {
        currentSignal    = Signal.GREEN;
        currentTimer     = 30;
        priorityMode     = true;
        pedestrianActive = false;
        priorityCount.incrementAndGet();
    }
}
