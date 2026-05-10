package com.trainticketing.app.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "trains")
public class Train extends BaseEntity<Long>
{
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private int capacity;
    public Train() {}
    public Train(String type, int capacity) {
        this.type = type;
        this.capacity = capacity;
    }
    public Train(Long id, String type, int capacity) {
        super.setId(id);
        this.type = type;
        this.capacity = capacity;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
