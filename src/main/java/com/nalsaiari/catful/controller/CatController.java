package com.nalsaiari.catful.controller;

import com.nalsaiari.catful.entity.Cat;
import com.nalsaiari.catful.service.CatService;
import com.nalsaiari.catful.entity.CatRequest;
import com.nalsaiari.catful.entity.CatMatch;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
///
/// complete updating method for cats
/// resume test accuracy
///  
///
@RestController
@RequestMapping("/catcentral")
public class CatController {
    private final CatService catService;

    public CatController(CatService catService) {
        this.catService = catService;

    }

    @GetMapping("/cats/lostcats")
    public List<Cat> lostCats() {
        return catService.lostCats();
    }

    @GetMapping("/cats/foundcats")
    public List<Cat> foundCats() {
        return catService.foundCats();
        
    }

    @PostMapping("/cats")
    public Cat addCat(@RequestBody CatRequest request) {
        return catService.addCat(request);
    }

    @DeleteMapping("/cats/{id}")
    public Cat deleteCat(@PathVariable Integer id) {
        return catService.deleteCat(id);

    }
    
    @PutMapping("/cats")
    public Cat updateCat(@RequestBody Cat cat) {
        return catService.updateCat(id);
    }

    
    @GetMapping("/cats/{id}/matches")
    public List<CatMatch> getMatches(@PathVariable int id) {
        return catService.getMatches(id);

        
    }









}
