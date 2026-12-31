package com.nalsaiari.catful.service;

import java.util.List;
import com.nalsaiari.catful.entity.Location;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;




@Service
public class GeocodingService {

    private final RestClient client = RestClient.builder()
            .baseUrl("https://nominatim.openstreetmap.org")
            .defaultHeader("User-Agent", "catful-student-project nasser1alsaiari@gmail.com")
            .build();

    public Location find(String place) {
        if (place == null || place.isBlank()) return null;
        String query = place.replaceFirst("(?i)^near\\s+", "");   // "near oak st" → "oak st"
        try {
            List<Result> results = client.get()
                    .uri(u -> u.path("/search")
                            .queryParam("q", "{q}")
                            .queryParam("format", "json")
                            .queryParam("limit", 1)
                            .build(query))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Result>>() {});

            if (results == null || results.isEmpty()) return null;
            Result first = results.get(0);
            return new Location(Double.parseDouble(first.lat()), Double.parseDouble(first.lon()));
        } catch (Exception e) {
            return null;   // couldn't look it up, so the scorer skips distance
        }
    }

    private record Result(String lat, String lon) {}
}