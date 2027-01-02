package com.nalsaiari.catful.service;

import org.springframework.stereotype.Service;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatMarking;
import com.nalsaiari.catful.entity.Location;

import java.time.temporal.ChronoUnit;

@Service
public class CatScorer {


    
   /**
    * Scores how likely two reports are the same cat, from 0 to 100.
    * Missing details count as half. Returns 0 if the cat was found
    * more than 2 days before it was lost.
    * 
    * Priority: 25% color, lastlocation, 20% markings, 15% last seen, 5% collar, age, breed
    */
    public double score(Cat lost, Cat found) {
        double totalScore = 0;
        double weightScore = 0;

     
        //Weight: 25%
        //Wrong color returns score: 0 
        if (lost.getColor() != null && found.getColor() != null) {
            if(lost.getColor().equals(found.getColor())) {
                totalScore += 1 * 0.25;
                weightScore += 0.25;
            } else {
                return 0;
            }
            
        } else {
            totalScore += 0.5 * 0.25;
            weightScore += 0.25;
        }
        
        //Weight: 25%
        weightScore += 0.25;
        if (lost.getLastLocation() != null && found.getLastLocation() != null) {
            double diffMiles = Location.milesTo(lost.getLastLocation(), found.getLastLocation());

            //Max difference is 15, exceeding treats score as 0
            double locationScore = Math.max(0, 1 - diffMiles / 15);
            totalScore += locationScore * 0.25;

        } else {
            totalScore += 0.5 * 0.25;
        }

        
        //Weight: 20%
        if (lost.getMarkings() != null && found.getMarkings() != null && !lost.getMarkings().isEmpty() && !found.getMarkings().isEmpty()) {
            double markingShared = 0;
            for (CatMarking marking : lost.getMarkings()) {
                if (found.getMarkings().contains(marking)) {
                    markingShared++;
                }
            } 

            // 1 means full match
            double markingScore = markingShared / ((found.getMarkings().size() + lost.getMarkings().size()) / 2.0);
            totalScore += markingScore * 0.2;
            weightScore += 0.2;

            
        } else {
            totalScore += 0.5 * 0.2;
            weightScore += 0.2;
        }
        
        
        //Weight: 15%
        weightScore += 0.15;
        if (lost.getLastSeen() != null && found.getLastSeen() != null) {
            double diffDays = ChronoUnit.DAYS.between(lost.getLastSeen(), found.getLastSeen());

            //allow for human error in timeline.
            if (diffDays < -2) {
                return 0;
                
            }

            diffDays = Math.max(0, diffDays);

            //Max difference is 50 days, exceeding it treats score as 0
            double dateScore = Math.max(0, 1 - diffDays/50);
            totalScore += dateScore * 0.15;

        } else {
            totalScore += 0.5 * 0.15;
        }
        

        //Weight: 5%, 
        if (lost.getAge() != null && found.getAge() != null){
            double diff = Math.abs(lost.getAge() - found.getAge());
            double ageScore = Math.max(0, 1 - diff/10);
            totalScore += ageScore * 0.05;
            weightScore += 0.05;
        } else {
            totalScore += 0.5 * 0.05;
            weightScore += 0.05;
        }


        //Weight: 5%
        weightScore += 0.05;
        if (lost.getBreed() != null && found.getBreed() != null) {
            
            if (lost.getBreed().equals(found.getBreed())){
                totalScore += 1 * 0.05;
            } else {
                totalScore += 0.3 * 0.05;
            }
        } else {
            totalScore += 0.5 * 0.05;
        }



        //Weight: 5%
        weightScore += 0.05;
        if (lost.getCollar() != null && found.getCollar() != null) {
            if (lost.getCollar().equals(found.getCollar())) {
                totalScore += 1 * 0.05;

            } else {
                totalScore += 0.2 * 0.05;
            }
        } else {
            totalScore += 0.5 * 0.05;
        }
        
        

        

        
        
        double score = totalScore / weightScore * 100;
        double roundedScore = Math.round(score * 10) / 10.0;

        //BONUS (NO IMPACT ON SCORE IF UNSATISFIED)
        //Weight: 15%
        if (lost.getName() != null && found.getName() != null){
            if (lost.getName().equalsIgnoreCase(found.getName())) {
                roundedScore = Math.min(100, roundedScore + 15);
            }
        }
        
        
        return roundedScore;



    }
}