package com.nalsaiari.catful.entity;

import java.time.LocalDate;
public record CatRequest(CatType catType, String name, Integer age, LocalDate lastSeen, String lastLocation, String description) {


}
