package com.traffic.model;

// Concrete strategy — slab-based fine calculation
public class SlabFineCalculator implements FineCalculator {

    private final int baseFine;

    public SlabFineCalculator(int baseFine) { this.baseFine = baseFine; }

    @Override
    public int computeFine(double speed, double limit, boolean isPriority) {
        if (isPriority) return 0;           // priority vehicles are exempt
        double excess = speed - limit;
        if (excess <= 0)  return 0;
        if (excess <= 10) return baseFine;
        if (excess <= 20) return baseFine * 2;
        if (excess <= 30) return baseFine * 4;
        if (excess <= 50) return baseFine * 10;
        return baseFine * 20;
    }
}
