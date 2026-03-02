package com.example.demo.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/webhook")
public class HubspotController {

    private final HubSpotService hubSpotService;

    public HubspotController(HubSpotService hubSpotService) {
        this.hubSpotService = hubSpotService;
    }


    @GetMapping("/test")
    public String helloWord() {
        return "helloWorld";
    }

    @PostMapping("/event")
    public String postEvent() throws IOException {
        HubspotBatchReadResponse a = hubSpotService.batchReadContacts(
                List.of("442436346614", "442441384662"),
                List.of("email", "firstname", "lastname", "phone", "company", "country")
        );
        System.out.println(a);

        return "Hello";

//        // sign
//        String signature = request.getHeader("X-HubSpot-Signature-v3");
//        String timestampHeader = request.getHeader("X-HubSpot-Request-Timestamp");
//        ObjectMapper objectMapper = new ObjectMapper();
//
//        long timestamp = Long.parseLong(timestampHeader);
//        String requestUri = request.getRequestURL().toString();
//        if (request.getQueryString() != null) {
//            requestUri += "?" + request.getQueryString();
//        }
//
//        String rawBody = new BufferedReader(request.getReader())
//                .lines()
//                .collect(Collectors.joining("\n"));
//
//        List<WebhookEvent> webhookEvents = objectMapper.readValue(
//                rawBody,
//                new TypeReference<List<WebhookEvent>>() {}
//        );
//
//
//        boolean isValid = HubSpotSignatureValidator.validateV3Signature(rawBody, requestUri, timestamp, signature);
//        //
//
//
//
//
//        return "helloWorld";
    }



}
