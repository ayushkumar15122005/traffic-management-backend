package com.traffic.scheduler;

import com.traffic.model.TrafficState;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// ═══════════════════════════════════════════════════════════════════════
//  SCHEDULER — 1-second tick
// ═══════════════════════════════════════════════════════════════════════
@Component
public class TrafficScheduler {

    private final TrafficState state;

    public TrafficScheduler(TrafficState state) {
        this.state = state;
        this.state.currentTimer = state.getDurationFor(TrafficState.Signal.GREEN);
    }

    @Scheduled(fixedRate = 1000)
    public void tick() {
        if (state.pedestrianActive) {
            state.pedestrianCountdown--;
            if (state.pedestrianCountdown <= 0) {
                state.pedestrianActive = false;
                state.currentSignal    = TrafficState.Signal.RED;
                state.currentTimer     = state.getDurationFor(TrafficState.Signal.RED);
            }
            return;
        }
        state.currentTimer--;
        if (state.currentTimer <= 0) state.advanceSignal();
    }
}
