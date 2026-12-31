package com.nalsaiari.catful.service;

import java.util.List;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.entity.CatMatch;
import com.nalsaiari.catful.entity.CatRequest;
import com.nalsaiari.catful.entity.CatType;
import com.nalsaiari.catful.entity.Location;
import com.nalsaiari.catful.repository.CatRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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

    private Cat getCat(Integer id) {
        Cat cat = catRepository.findById(id).orElse(null);
        if (cat == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No cat associated with ID: " + id);
        }
        return cat;
    }
    
    public List<Cat> lostCats() {
        return catRepository.findByCatType(CatType.LOST);
    }

    public List<Cat> foundCats() {
        return catRepository.findByCatType(CatType.FOUND);
    }

    public Cat addCat(CatRequest request) {
        if (request.catType() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cat must contain a type: LOST OR FOUND");
        }
        Cat catAi = parser.parse(request.description());
        Location location = geocoder.find(request.lastLocation());
        Cat cat = new Cat(request.catType(), request.name(), request.age(), catAi.getColor(), catAi.getBreed(), catAi.getMarkings(), catAi.getCollar(), request.lastSeen(), location);

        return catRepository.save(cat);
    }

    public Cat deleteCat(Integer id) {
        Cat cat = getCat(id);
        catRepository.deleteById(id);

        return cat;
    }


    /**
     * Updates only the fields that were sent. If Gemini or the geocoder
     * can't read a new value, the old one is kept.
     */
    public Cat updateCat(int id, CatRequest request) {
        Cat cat = getCat(id);
        
        if (request.name() != null) {
            cat.setName(request.name());
        }

        if(request.age() != null) {
            cat.setAge(request.age());
        }
        
        if(request.lastSeen() != null) {
            cat.setLastSeen(request.lastSeen());
        }
        if (request.lastLocation() != null) {
            Location location = geocoder.find(request.lastLocation());
            if (location != null){
                cat.setLastLocation(location);
            }
        }
        if (request.description() != null) {
            Cat catAi = parser.parse(request.description());
            if (catAi.getColor() != null) {cat.setColor(catAi.getColor());}
            if (catAi.getBreed() != null) {cat.setBreed(catAi.getBreed());}
            if (catAi.getMarkings() != null && !catAi.getMarkings().isEmpty()) { cat.setMarkings(catAi.getMarkings());}
            if (catAi.getCollar() != null) { cat.setCollar(catAi.getCollar());}

        }

        catRepository.save(cat);
        return cat;
        
    }

    
    public List<CatMatch> getMatches(int id) {
        Cat cat = getCat(id);
        if (cat.getCatType() != CatType.LOST) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cat type must be LOST");
        }
        return catMatcher.findMatches(cat);

    }
}
