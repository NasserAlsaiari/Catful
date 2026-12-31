package com.nalsaiari.catful.service;

import org.springframework.stereotype.Service;

import com.nalsaiari.catful.entity.Cat;

@Service
public class CatParserAI {

    private final AiService aiService;

    public CatParserAI(AiService aiService) {
        this.aiService = aiService;
    }

    public Cat parse(String catString) {
        try{
            return aiService.chat(catString);
        } catch (Exception e){
            System.out.println("Gemini failed: " + e.getMessage() + " Cause: " + e.getCause());
            return new Cat();
        }
        
    }

    


}
