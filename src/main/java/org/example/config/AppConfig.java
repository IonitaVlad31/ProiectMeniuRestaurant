package org.example.config;

public final class AppConfig {
    private String restaurantName;
    private double TVARate;

    public String getRestaurantName() {
        return restaurantName;
    }

    public double getTVARate() {
        return TVARate;
    }

    @java.lang.Override
    public java.lang.String toString() {
        return "AppConfig{" +
                "restaurantName='" + restaurantName + '\'' +
                ", TVARate=" + TVARate +
                '}';
    }
}