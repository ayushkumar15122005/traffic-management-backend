package com.traffic.model;

// ═══════════════════════════════════════════════════════════════════════
//  OOP — ABSTRACTION (Polymorphism):
//  FineCalculator is an interface. Any class needing fine logic
//  calls computeFine() without knowing the slab implementation detail.
//  A different strategy (e.g. zone-based) can be swapped in without
//  changing callers — open/closed principle.
// ═══════════════════════════════════════════════════════════════════════
public interface FineCalculator {
    /**
     * @param speed      recorded speed (km/h)
     * @param limit      speed limit for the zone (km/h)
     * @param isPriority true if the vehicle has priority status
     * @return fine amount in INR (0 if no violation or priority exempt)
     */
    int computeFine(double speed, double limit, boolean isPriority);
}
