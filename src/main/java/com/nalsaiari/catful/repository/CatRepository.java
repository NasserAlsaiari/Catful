package com.nalsaiari.catful.repository;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.nalsaiari.catful.entity.Cat;

@Repository
public class CatRepository {
    HashMap<Integer, Cat> foundCats = new HashMap<>();
    HashMap<Integer, Cat> lostCats = new HashMap<>();
    int id = 1;
    int id2 = 1;

    public Map<Integer, Cat> foundCats() {
        return foundCats;
    }

    public Cat addFoundCat(Cat cat) {
        Cat catWithId = cat.withId(id);
        foundCats.put(id, catWithId);
        id++;
        return catWithId;

    }

    public Cat removeFoundCat(Integer id) {
        return foundCats.remove(id);
    }

    public Map<Integer, Cat> lostCats() {
        return lostCats;
    }

    public Cat addLostCat(Cat cat) {
        Cat catWithId = cat.withId(id2);
        lostCats.put(id2, catWithId);
        id2++;
        return catWithId;
        
    }
    public Cat removeLastCat(Integer id) {
        return lostCats.remove(id);
    }

}
