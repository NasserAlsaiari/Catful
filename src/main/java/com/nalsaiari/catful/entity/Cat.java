package com.nalsaiari.catful.entity;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Entity;


//@Entity //Create table for class in DB
public record Cat(Integer id, String name, Integer age, CatColor color, CatBreed breed, HashSet<CatMarking> markings, CatCollar collar, LocalDate lastSeen, Location lastLocation) {
    public Cat withId(Integer id) {
        return new Cat(id, name, age, color, breed, markings, collar, lastSeen, lastLocation);

    }

}
