package com.trainticketing.app.dto;

import java.time.LocalDateTime;

public class SegmentDTO
{
    private Long trainId;
    private Long routeId;
    private Long fromStationId;
    private Long toStationId;
    private String fromStationName;
    private String toStationName;
    private String trainType;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    public SegmentDTO() {}
    public SegmentDTO(Long trainId, Long routeId, Long fromStationId, Long toStationId, String fromStationName, String toStationName, String trainType, LocalDateTime departureTime, LocalDateTime arrivalTime)
    {
        this.trainId = trainId;
        this.routeId = routeId;
        this.fromStationId = fromStationId;
        this.toStationId = toStationId;
        this.fromStationName = fromStationName;
        this.toStationName = toStationName;
        this.trainType = trainType;
        this.departureTime = departureTime;
    }
    public Long getTrainId() { return trainId; }
    public void setTrainId(Long trainId) { this.trainId = trainId; }
    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }
    public Long getFromStationId() { return fromStationId; }
    public void setFromStationId(Long fromStationId) { this.fromStationId = fromStationId; }
    public Long getToStationId() { return toStationId; }
    public void setToStationId(Long toStationId) { this.toStationId = toStationId; }
    public String getFromStationName() { return fromStationName; }
    public void setFromStationName(String fromStationName) { this.fromStationName = fromStationName; }
    public String getToStationName() { return toStationName; }
    public void setToStationName(String toStationName) { this.toStationName = toStationName; }
    public String getTrainType() { return trainType; }
    public void setTrainType(String trainType) { this.trainType = trainType; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
}
