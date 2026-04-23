package com.example.smartcampus;

public class GeofenceUtils {

    // Radius of the earth in kilometers
    private static final int EARTH_RADIUS_KM = 6371;

    /**
     * Calculates the distance in meters between two GPS coordinates using the Haversine formula.
     */
    public static double calculateDistanceInMeters(double startLat, double startLng, double endLat, double endLng) {

        // 1. Convert decimal degrees to radians
        double dLat = Math.toRadians(endLat - startLat);
        double dLng = Math.toRadians(endLng - startLng);

        double startLatRad = Math.toRadians(startLat);
        double endLatRad = Math.toRadians(endLat);

        // 2. Apply the Haversine formula
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(startLatRad) * Math.cos(endLatRad) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // 3. Calculate the distance in kilometers, then convert to meters
        double distanceInKm = EARTH_RADIUS_KM * c;
        return distanceInKm * 1000;
    }
}