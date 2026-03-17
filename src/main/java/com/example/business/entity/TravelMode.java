package com.example.business.entity;

/**
 * Enum representing different modes of travel
 */
public enum TravelMode {
    CAR("Car/Drive"),
    MRT("MRT/Metro"),
    BUS("Bus"),
    WALK("Walk"),
    TAXI("Taxi"),
    BICYCLE("Bicycle");

    private final String displayName;

    TravelMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
