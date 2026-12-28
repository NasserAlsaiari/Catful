package com.nalsaiari.catful.entity;

@Entity
public record Location(double longitude, double latitude) {

    public static double milesTo(Location from, Location to) {
        double milesNorth = (to.latitude() - from.latitude()) * 69;
        double milesEast = (to.longitude() - from.longitude()) * 69 * Math.cos(Math.toRadians(from.latitude()));
        
        //Pythagorean theorem
        return Math.sqrt(milesNorth * milesNorth + milesEast * milesEast);

    }

}
