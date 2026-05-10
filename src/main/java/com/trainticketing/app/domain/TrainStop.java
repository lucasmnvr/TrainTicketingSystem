package com.trainticketing.app.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "train_stops")
public class TrainStop extends BaseEntity<Long>
{
    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;
    @ManyToOne
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;
    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;
    private LocalDateTime arrivalTime;
    private LocalDateTime departureTime;
    @Column(name="stop_order")
    private int stopOrder;
    public TrainStop() {}
    public TrainStop(Station station, Train train, Route route, LocalDateTime arrivalTime, LocalDateTime departureTime, int stopOrder) {
        this.station = station;
        this.train = train;
        this.route = route;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopOrder = stopOrder;
    }
    public TrainStop(Long id, Station station, Train train, Route route, LocalDateTime arrivalTime, LocalDateTime departureTime, int stopOrder) {
        super.setId(id);
        this.station = station;
        this.train = train;
        this.route = route;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopOrder = stopOrder;
    }
    public Station getStation() { return station; }
    public void setStation(Station station) { this.station = station; }
    public Train getTrain() { return train; }
    public void setTrain(Train train) { this.train = train; }
    public Route getRoute() { return route; }
    public void setRoute(Route route) { this.route = route; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public int getStopOrder() { return stopOrder; }
    public void setStopOrder(int stopOrder) { this.stopOrder = stopOrder; }
}
