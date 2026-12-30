package com.nalsaiari.catful.service;

import org.springframework.stereotype.Service;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatMarking;
import com.nalsaiari.catful.entity.Location;

import java.time.temporal.ChronoUnit;

@Service
public class CatScorer {
    
   
    public double score(Cat lost, Cat found) {
        double sum = 0;
        int compared = 0;

        if (lost.getName() != null && found.getName() != null){
                if (!lost.getName().equalsIgnoreCase(found.getName())) {
                    compared++;
                }else {
                    sum++;
                    compared++;
                }
        }
        
        
        if (lost.getAge() != null && found.getAge() != null){
            double diff = Math.abs(lost.getAge() - found.getAge());
            double ageScore = Math.max(0, 1 - diff/10);
            sum += ageScore;
            compared++;
        }

        if (lost.getColor() != null && found.getColor() != null) {
            if(!lost.getColor().equals(found.getColor())) {
                compared++;
            } else {
                sum++;
                compared++;
            }
            
        }
        
        //enum
        if (lost.getBreed() != null && found.getBreed() != null) {
            if (!lost.getBreed().equals(found.getBreed())){
                compared++;
            }else{
                sum++;
                compared++;
            }
        }
       
        if (lost.getMarkings() != null && found.getMarkings() != null && lost.getMarkings().size() != 0 && found.getMarkings().size() != 0) {
            double markingShared = 0;
            for (CatMarking marking : lost.getMarkings()) {
                if (found.getMarkings().contains(marking)) {
                    markingShared++;
                }
            }

            // 1 means full match
            double markingScore = markingShared / (found.getMarkings().size() >= lost.getMarkings().size() ? found.getMarkings().size() : lost.getMarkings().size());
            sum += markingScore;
            compared++;

            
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
            compared++;
            

        }
  

        if (lost.getLastLocation() != null && found.getLastLocation() != null) {
            double diffMiles = Location.milesTo(lost.getLastLocation(), found.getLastLocation());
            double locationScore = Math.max(0, 1 - diffMiles / 15);
            sum += locationScore;
            compared++;
        }

        double score = (compared == 0 ? 0 : sum / compared * 100);
        double roundedScore = Math.round(score * 10) / 10.0;

        return roundedScore;



    }
}