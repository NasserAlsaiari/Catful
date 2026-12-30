package com.nalsaiari.catful.service;

import org.springframework.stereotype.Service;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatMarking;
import com.nalsaiari.catful.entity.Location;

import java.time.temporal.ChronoUnit;

@Service
public class CatScorer {
    
    /**
     * adding 1 means full match
     * compare name with equals() if both are non null
     * age: get the absolute difference between the ages
     *      the score will be 1 - diff/10 or 0, whichever is larger
     * color: compare with equals() if both are non null
     * breed: compare with equals if both are non null
     * markings: compare with equals if both are non null
     * collar: compare with equals if both are non null
     * lastSeen: get difference, 1 - diff/10 or 0 whichever is larger
     * last location: get difference 
     * 
     */
    public double score(Cat lost, Cat found) {
        double sum = 0;
        double compared = 0;

        if (lost.name() != null && found.name() != null){
                if (!lost.name().equalsIgnoreCase(found.name())) {
                    compared++;
                }else {
                    sum++;
                    compared++;
                }
        }
        
        
        if (lost.age() != null && found.age() != null){
            double diff = Math.abs(lost.age() - found.age());
            double ageScore = Math.max(0, 1 - diff/10);
            sum += ageScore;
            compared++;
        }

        if (lost.color() != null && found.color() != null) {
            if(!lost.color().equals(found.color())) {
                compared++;
            } else {
                sum++;
                compared++;
            }
            
        }
        
        //enum
        if (lost.breed() != null && found.breed() != null) {
            if (!lost.breed().equals(found.breed())){
                compared++;
            }else{
                sum++;
                compared++;
            }
        }
       
        if (lost.markings() != null && found.markings() != null) {
            double markingShared = 0;
            for (CatMarking marking : lost.markings()) {
                if (found.markings().contains(marking)) {
                    markingShared++;
                }
            }
            if (lost.markings().size() != 0){
                sum+= markingShared / lost.markings().size();
                compared++;
            }

            
        }
        
        if (lost.lastSeen() != null && found.lastSeen() != null) {
            double diffDays = ChronoUnit.DAYS.between(lost.lastSeen(), found.lastSeen());

            //allow for human error in timeline.
            if (diffDays < 0) {
                if (diffDays < -2) {
                    return 0;
                }
                compared++;
                sum++;
            } else {

                double dateScore = Math.max(0, 1 - diffDays/50);
                sum += dateScore;
                compared++;
            }

        }
  

        if (lost.lastLocation() != null && found.lastLocation() != null) {
            double diffMiles = Location.milesTo(lost.lastLocation(), found.lastLocation());
            double locationScore = Math.max(0, 1 - diffMiles / 15);
            sum += locationScore;
            compared++;
        }

        double score = (compared == 0 ? 0 : sum / compared * 100);
        double roundedScore = Math.round(score * 10) / 10.0;

        return roundedScore;



    }
}