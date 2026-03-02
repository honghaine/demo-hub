package com.example.demo.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HubSpotService {

    private final HubSpotClient hubSpotClient;

    public HubSpotService(HubSpotClient hubSpotClient) {
        this.hubSpotClient = hubSpotClient;
    }

    public HubspotBatchReadResponse batchReadContacts(
            List<String> ids,
            List<String> properties
    ) {

        HubspotBatchReadRequest request =
                HubspotBatchReadRequest.builder()
                        .inputs(ids.stream()
                                .map(HubspotBatchReadRequest.Input::new)
                                .toList())
                        .properties(properties)
                        .build();

        return hubSpotClient.post(
                "/crm/v3/objects/contacts/batch/read",
                request,
                HubspotBatchReadResponse.class
        );
    }
}
