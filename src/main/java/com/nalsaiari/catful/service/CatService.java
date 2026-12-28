package com.nalsaiari.catful.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatMatch;
import com.nalsaiari.catful.entity.CatRequest;
import com.nalsaiari.catful.entity.Location;
import com.nalsaiari.catful.repository.CatRepository;

import org.springframework.stereotype.Service;

@Service
public class CatService {
    private final CatRepository catRepository;
    private final CatParserAI parser;
    private final GeocodingService geocoder;
    private final CatMatcher catMatcher;

    public CatService(CatRepository catRepository, CatParserAI parser, GeocodingService geocoder, CatMatcher catMatcher) {
        this.catRepository = catRepository;
        this.parser = parser;
        this.geocoder = geocoder;
        this.catMatcher = catMatcher;

    }

    public Map<Integer, Cat> foundCats() {
        return catRepository.foundCats();
    }

    public Cat addFoundCat(CatRequest request) {
        Cat catAi = parser.parse(request.description());
        Location location = geocoder.find(request.lastLocation());
        Cat cat = new Cat(null, request.name(), request.age(), catAi.color(), catAi.breed(), catAi.markings(), catAi.collar(), request.lastSeen(), location);

        return catRepository.addFoundCat(cat);
    }

    public Cat removeFoundCat(Integer id) {
        return catRepository.removeFoundCat(id);
    }

    public Map<Integer, Cat> lostCats() {
        return catRepository.lostCats();
    }

    public Cat addLostCat(CatRequest request) {
        Cat catAi = parser.parse(request.description());
        Location location = geocoder.find(request.lastLocation());
        Cat cat = new Cat(null, request.name(), request.age(), catAi.color(), catAi.breed(), catAi.markings(), catAi.collar(), request.lastSeen(), location);
        return catRepository.addLostCat(cat);
    }

    public Cat removeLostCat(Integer id) {
        return catRepository.removeLastCat(id);
    }

    private Cat getLostCat(int id) {
        return catRepository.lostCats().get(id);
        
    }
    
    public List<CatMatch> getMatches(int id) {
        Cat cat = getLostCat(id);
        return catMatcher.findMatches(cat);

    }




}
