package com.nalsaiari.catful.entity;

import jakarta.persistence.Embeddable;

@Embeddable //make columns for latitude and longitude in Cat table
public record Location(double latitude, double longitude) {

    public static double milesTo(Location from, Location to) {
        double milesNorth = (to.latitude() - from.latitude()) * 69;
        double milesEast = (to.longitude() - from.longitude()) * 69 * Math.cos(Math.toRadians(from.latitude()));
        
        //Pythagorean theorem
        return Math.sqrt(milesNorth * milesNorth + milesEast * milesEast);

    }

}
