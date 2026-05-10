package com.trainticketing.app.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "stations")
public class Station extends BaseEntity<Long>
{
    @Column(unique = true, nullable = false)
    private String name;
    public Station() {}
    public Station(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
}
