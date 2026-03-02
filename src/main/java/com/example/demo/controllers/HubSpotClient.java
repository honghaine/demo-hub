package com.example.demo.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HubSpotClient {

    private final RestTemplate restTemplate;

    @Value("${hubspot.base-url}")
    private String baseUrl;

    @Value("${token}")
    private String token;

    public HubSpotClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public <T, R> R post(String uri, T body, Class<R> responseType) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<T> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<R> response = restTemplate.exchange(
                baseUrl + uri,
                HttpMethod.POST,
                requestEntity,
                responseType
        );

        return response.getBody();
    }
}
