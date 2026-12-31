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

    /**
     * Scores every found cat against the lost cat and returns the 10 best,
     * highest score first.
     */
    public List<CatMatch> findMatches(Cat lost) {
        PriorityQueue<CatMatch> scoresPq = new PriorityQueue<>();

        for(Cat found : catRepo.findByCatType(CatType.FOUND)) {
           CatMatch match = new CatMatch(found, catScorer.score(lost, found));
           scoresPq.add(match);
        }

        List<CatMatch> scores = new LinkedList<>();

        for (int i = 0; i < 10 && !scoresPq.isEmpty(); i++) {
            scores.add(scoresPq.poll());
        }
        
        return scores;

    }

}
