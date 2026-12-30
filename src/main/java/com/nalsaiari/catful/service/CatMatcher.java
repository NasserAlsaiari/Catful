package com.nalsaiari.catful.service;

import java.util.LinkedList;
import java.util.List;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatMatch;
import com.nalsaiari.catful.entity.CatType;
import com.nalsaiari.catful.repository.CatRepository;
import java.util.PriorityQueue;

import org.springframework.stereotype.Service;
@Service
public class CatMatcher {
    private final CatScorer catScorer;
    private final CatRepository catRepo;

    public CatMatcher(CatScorer catScorer, CatRepository catRepo) {
        this.catScorer = catScorer;
        this.catRepo = catRepo;
    }


    //given a lost cat, run cat scorer on every found cat, return a list of cat match objects in descending order
   
    public List<CatMatch> findMatches(Cat lost) {
        PriorityQueue<CatMatch> scoresPq = new PriorityQueue<>();

        for(Cat found : catRepo.findByCatType(CatType.FOUND)) {
            //call cat scorer on lost and cat, make new catmatch, add to scores
           CatMatch match = new CatMatch(found, catScorer.score(lost, found));
           scoresPq.add(match);
        }
        List<CatMatch> scores = new LinkedList<>();
        for (int i = 0; i < 10 && scoresPq.size() != 0; i++) {
            scores.add(scoresPq.poll());
        }
        
        return scores;

    }

}
