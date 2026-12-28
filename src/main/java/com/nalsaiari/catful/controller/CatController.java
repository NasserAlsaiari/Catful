package com.nalsaiari.catful.controller;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.service.AiService;
import com.nalsaiari.catful.service.CatService;
import com.nalsaiari.catful.entity.CatRequest;
import com.nalsaiari.catful.entity.CatMatch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catcentral")
public class CatController {
    CatService catService;
    AiService aiService;

    public CatController(CatService catService, AiService aiService) {
        this.catService = catService;
        this.aiService = aiService;

    }

    @GetMapping("/foundcats")
    public Map<Integer, Cat> foundCats() {
        return catService.foundCats();
        
    }

    @PostMapping("/foundcats")
    public Cat addFoundCat(@RequestBody CatRequest request) {
        return catService.addFoundCat(request);
    }

    @DeleteMapping("/foundcats")
    public Cat removeFoundCat(@RequestBody Integer id) {
        return catService.removeFoundCat(id);

    }

    @GetMapping("/lostcats")
    public Map<Integer, Cat> lostCats() {
        return catService.lostCats();
    }

    @PostMapping("/lostcats")
    public Cat addLostCat(@RequestBody CatRequest request) {
        return catService.addLostCat(request);

    }

    @DeleteMapping("/lostcats")
    public Cat removeLostCat(@RequestBody Integer id) {
        return catService.removeLostCat(id);

    }

    @GetMapping("/lostcats/{id}/matches")
    public List<CatMatch> getMatches(@PathVariable int id) {
        //get the cat with id, return cat matcher
        return catService.getMatches(id);

        
    }









}
