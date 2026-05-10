package com.trainticketing.app.domain;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "routes")
public class Route extends BaseEntity<Long>
{
    @Column(nullable = false)
    private String name;
    @OneToMany(mappedBy = "route", cascade= CascadeType.ALL, orphanRemoval = true)
    private List<TrainStop> trainStops;
    public Route() {}
    public Route(String name) {
        this.name = name;
    }
    public Route(Long id, String name) {
        super.setId(id);
        this.name = name;
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<TrainStop> getTrainStops() { return trainStops; }
    public void setTrainStops(List<TrainStop> trainStops) { this.trainStops = trainStops; }
}
