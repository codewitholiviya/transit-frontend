package com.transit.transit_companion.model;

public class JourneyStatus {

    private String currentStop;
    private String nextStop;
    private int progress;
    private String eta;
    private String delay;
    private String actualTime;

    public JourneyStatus(
            String currentStop,
            String nextStop,
            int progress,
            String eta,
            String delay,
            String actualTime) {

        this.currentStop = currentStop;
        this.nextStop = nextStop;
        this.progress = progress;
        this.eta = eta;
        this.delay = delay;
        this.actualTime = actualTime;
    }

    public String getCurrentStop() {
        return currentStop;
    }

    public String getNextStop() {
        return nextStop;
    }

    public int getProgress() {
        return progress;
    }

    public String getEta() {
        return eta;
    }

    public String getDelay() {
        return delay;
    }

    public String getActualTime() {
        return actualTime;
    }
}