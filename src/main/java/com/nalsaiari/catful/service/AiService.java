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
        return chatClient.prompt(prompt).system("Fill in the Cat object using the prompt from the user. If some fields are not available in the prompt then set it as null. ")
        .call()
        .entity(Cat.class);
    }

    
    
}
