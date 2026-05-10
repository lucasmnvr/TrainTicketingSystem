package com.trainticketing.app.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking extends BaseEntity<Long>
{
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;
    @ManyToOne
    @JoinColumn(name = "departure_station_id", nullable = false)
    private Station departureStation;
    @ManyToOne
    @JoinColumn(name = "arrival_station_id", nullable = false)
    private Station arrivalStation;
    @Column(nullable = false)
    private int numberOfTickets;
    @Column(nullable = false)
    private LocalDateTime bookingDate;
    public Booking() {}
    public Booking(User user, Train train, Station departureStation, Station arrivalStation, int numberOfTickets, LocalDateTime bookingDate) {
        this.user = user;
        this.train = train;
        this.departureStation = departureStation;
        this.arrivalStation = arrivalStation;
        this.numberOfTickets = numberOfTickets;
        this.bookingDate = bookingDate;
    }
    public Booking(Long id, User user, Train train, Station departureStation, Station arrivalStation, int numberOfTickets, LocalDateTime bookingDate) {
        super.setId(id);
        this.user = user;
        this.train = train;
        this.departureStation = departureStation;
        this.arrivalStation = arrivalStation;
        this.numberOfTickets = numberOfTickets;
        this.bookingDate = bookingDate;
    }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Train getTrain() { return train; }
    public void setTrain(Train train) { this.train = train; }
    public Station getDepartureStation() { return departureStation; }
    public void setDepartureStation(Station departureStation) { this.departureStation = departureStation; }
    public Station getArrivalStation() { return arrivalStation; }
    public void setArrivalStation(Station arrivalStation) { this.arrivalStation = arrivalStation; }
    public int getNumberOfTickets() { return numberOfTickets; }
    public void setNumberOfTickets(int numberOfTickets) { this.numberOfTickets = numberOfTickets; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
}
