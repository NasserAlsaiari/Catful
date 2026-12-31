package com.nalsaiari.catful.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.nalsaiari.catful.entity.Cat;

@Service
public class AiService {
    private final ChatClient chatClient;

    AiService(ChatClient.Builder builder) {
        chatClient = builder.build();
    }

    public Cat chat(String prompt) {
        return chatClient.prompt(prompt).system("""
        Extract the cat's details from the user's description.
        For each field, pick the closest value from the list, even if the wording is different.
        For example, "wearing little white socks" is WHITE_PAWS.
        Include every marking that is mentioned.
        If something isn't mentioned, set it to null. Do not guess.
        """)
        .call()
        .entity(Cat.class);
    }

    
    
}
