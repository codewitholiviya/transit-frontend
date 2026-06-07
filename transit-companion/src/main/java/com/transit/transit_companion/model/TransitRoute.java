package com.transit.transit_companion.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "routes")
public class TransitRoute {

    @Id
    private String id;

    private String routeNumber;
    private String type;
    private String name;

    private String from;
    private String to;

    private int delayMinutes;
    private String status;

    private List<Stop> stops;

    private String scheduledArrival;
    private String actualArrival;

    private int progressPercent;

    public TransitRoute() {
    }

    public TransitRoute(
            String routeNumber,
            String type,
            String name,
            String from,
            String to,
            int delayMinutes,
            String status,
            List<Stop> stops,
            String scheduledArrival,
            String actualArrival,
            int progressPercent) {

        this.routeNumber = routeNumber;
        this.type = type;
        this.name = name;
        this.from = from;
        this.to = to;
        this.delayMinutes = delayMinutes;
        this.status = status;
        this.stops = stops;
        this.scheduledArrival = scheduledArrival;
        this.actualArrival = actualArrival;
        this.progressPercent = progressPercent;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRouteNumber() {
        return routeNumber;
    }

    public void setRouteNumber(String routeNumber) {
        this.routeNumber = routeNumber;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }

    public void setDelayMinutes(int delayMinutes) {
        this.delayMinutes = delayMinutes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Stop> getStops() {
        return stops;
    }

    public void setStops(List<Stop> stops) {
        this.stops = stops;
    }

    public String getScheduledArrival() {
        return scheduledArrival;
    }

    public void setScheduledArrival(String scheduledArrival) {
        this.scheduledArrival = scheduledArrival;
    }

    public String getActualArrival() {
        return actualArrival;
    }

    public void setActualArrival(String actualArrival) {
        this.actualArrival = actualArrival;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(int progressPercent) {
        this.progressPercent = progressPercent;
    }
}