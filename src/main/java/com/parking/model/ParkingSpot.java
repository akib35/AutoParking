package com.parking.model;

import jakarta.persistence.*;

@Entity  // This tells JPA that this class represents a database table
@Table(name = "parking_spots")  // The database table name
public class ParkingSpot {
    @Id  // This field is the primary key in the database
    private String id;  // Unique identifier for the spot, like "L1-001"

    private int level;  // Which floor/level the spot is on (1, 2, 3, etc.)

    @Enumerated(EnumType.STRING)  // Store the enum as a string in the database
    @Column(name = "spot_type")  // Database column name
    private SpotType type;  // What type of spot this is (compact, standard, etc.)

    @Column(name = "distance_from_entrance")  // Database column name
    private int distanceFromEntrance;  // How far from the entrance (in meters or steps)

    @Column(name = "is_occupied")  // Database column name
    private boolean isOccupied;  // true if someone is parked here, false if empty

    // Getters and setters (methods to get and set the values)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public SpotType getType() { return type; }
    public void setType(SpotType type) { this.type = type; }

    public int getDistanceFromEntrance() { return distanceFromEntrance; }
    public void setDistanceFromEntrance(int distanceFromEntrance) { this.distanceFromEntrance = distanceFromEntrance; }

    public boolean isOccupied() { return isOccupied; }
    public void setOccupied(boolean occupied) { isOccupied = occupied; }

    // Enum for different types of parking spots
    public enum SpotType {
        COMPACT,    // Small spots for compact cars
        STANDARD,   // Normal size spots
        HANDICAPPED, // Special spots for handicapped drivers
        VIP         // Premium spots for VIP customers
    }
}
