package com.nalsaiari.catful.entity;

public record CatMatch(Cat found, double score) implements Comparable<CatMatch>{

    @Override
    public int compareTo(CatMatch other) {
        return Double.compare(other.score(), this.score());



    }

}
