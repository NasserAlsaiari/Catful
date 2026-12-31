package com.nalsaiari.catful.service;

import org.springframework.stereotype.Service;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatMarking;
import com.nalsaiari.catful.entity.Location;

import java.time.temporal.ChronoUnit;

@Service
public class CatScorer {

    private final int categories = 7;
    
   /**
    * Scores how likely two reports are the same cat, from 0 to 100.
    * Missing details count as half. Returns 0 if the cat was found
    * more than 2 days before it was lost.
    */
    public double score(Cat lost, Cat found) {
        double sum = 0;

        if (lost.getName() != null && found.getName() != null){
            if (lost.getName().equalsIgnoreCase(found.getName())) {
                sum++;

            }
        } else {
            sum += 0.5;
        }
        
        
        if (lost.getAge() != null && found.getAge() != null){
            double diff = Math.abs(lost.getAge() - found.getAge());
            double ageScore = Math.max(0, 1 - diff/10);
            sum += ageScore;
        } else {
            sum += 0.5;
        }

        if (lost.getColor() != null && found.getColor() != null) {
            if(lost.getColor().equals(found.getColor())) {
                sum++;
            }
            
        } else {
            sum += 0.5;
        }
        
        if (lost.getBreed() != null && found.getBreed() != null) {
            if (lost.getBreed().equals(found.getBreed())){
                sum++;
            }
        } else {
            sum += 0.5;
        }
       
        if (lost.getMarkings() != null && found.getMarkings() != null && lost.getMarkings().size() != 0 && !found.getMarkings().isEmpty()) {
            double markingShared = 0;
            for (CatMarking marking : lost.getMarkings()) {
                if (found.getMarkings().contains(marking)) {
                    markingShared++;
                }
            } 

            // 1 means full match
            double markingScore = markingShared / (found.getMarkings().size() >= lost.getMarkings().size() ? found.getMarkings().size() : lost.getMarkings().size());
            sum += markingScore;

            
        } else {
            sum += 0.5;
        }
        
        if (lost.getLastSeen() != null && found.getLastSeen() != null) {
            double diffDays = ChronoUnit.DAYS.between(lost.getLastSeen(), found.getLastSeen());

            //allow for human error in timeline.
            if (diffDays < -2) {
                return 0;
                
            }

            diffDays = Math.max(0, diffDays);

            double dateScore = Math.max(0, 1 - diffDays/50);
            sum += dateScore;
            

        } else {
            sum += 0.5;
        }
  

        if (lost.getLastLocation() != null && found.getLastLocation() != null) {
            double diffMiles = Location.milesTo(lost.getLastLocation(), found.getLastLocation());
            double locationScore = Math.max(0, 1 - diffMiles / 15);
            sum += locationScore;
        } else {
            sum += 0.5;
        }

        double score = sum / categories * 100;
        double roundedScore = Math.round(score * 10) / 10.0;

        return roundedScore;



    }
}