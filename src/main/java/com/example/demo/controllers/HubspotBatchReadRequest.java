package com.example.demo.controllers;

import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class HubspotBatchReadRequest {

    private List<Input> inputs;
    private List<String> properties;
    private List<String> propertiesWithHistory;
    private String idProperty;
    
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class Input {
        private String id;
    }
}