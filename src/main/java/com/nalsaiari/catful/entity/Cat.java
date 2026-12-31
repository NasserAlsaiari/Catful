package com.nalsaiari.catful.entity;

import java.time.LocalDate;
import java.util.Set;

import jakarta.persistence.*;


@Entity //Create table for class in DB

public class Cat{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private CatType catType;

    private String name;
    private Integer age;

    @Enumerated(EnumType.STRING)
    private CatColor color;

    @Enumerated(EnumType.STRING)
    private CatBreed breed;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<CatMarking> markings;
    
    @Enumerated(EnumType.STRING)
    private CatCollar collar;

    private LocalDate lastSeen;

    @Embedded
    private Location lastLocation;

    public Cat(){}

    public Cat(CatType catType, String name, Integer age, CatColor color, CatBreed breed, Set<CatMarking> markings, CatCollar collar, LocalDate lastSeen, Location lastLocation){
        this.catType = catType;
        this.name = name;
        this.age = age;
        this.color = color;
        this.breed = breed;
        this.markings = markings;
        this.collar = collar;
        this.lastSeen = lastSeen;
        this.lastLocation = lastLocation;
    }
    
    

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public void setColor(CatColor color) {
        this.color = color;
    }

    public void setBreed(CatBreed breed) {
        this.breed = breed;
    }

    public void setMarkings(Set<CatMarking> markings) {
        this.markings = markings;
    }

    public void setCollar(CatCollar collar) {
        this.collar = collar;
    }

    public void setLastSeen(LocalDate lastSeen) {
        this.lastSeen = lastSeen;
    }

    public void setLastLocation(Location lastLocation) {
        this.lastLocation = lastLocation;
    }

    public Integer getId() {
        return id;
    }

    public CatType getCatType() {
        return catType;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }

    public CatColor getColor() {
        return color;
    }

    public CatBreed getBreed() {
        return breed;
    }

    public Set<CatMarking> getMarkings() {
        return markings;
    }

    public CatCollar getCollar() {
        return collar;
    }

    public LocalDate getLastSeen() {
        return lastSeen;
    }

    public Location getLastLocation() {
        return lastLocation;
    }


    


   
}
