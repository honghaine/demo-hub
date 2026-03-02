package com.example.demo.controllers;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class HubspotBatchReadResponse {

    private List<Result> results;

    @Data
    public static class Result {
        private String id;
        private Map<String, Object> properties;
    }
}