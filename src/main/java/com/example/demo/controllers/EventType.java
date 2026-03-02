package com.example.demo.controllers;

import lombok.Getter;

@Getter
public enum EventType {
    // Contact Event
    CONTACT_CREATION("contact.creation"),
    CONTACT_PROPERTY_CHANGE("contact.propertyChange"),
    CONTACT_DELETION("contact.deletion"),
    CONTACT_MERGE("contact.merge"),

    // Company Events
    COMPANY_CREATION("company.creation"),
    COMPANY_PROPERTY_CHANGE("company.propertyChange"),
    COMPANY_DELETION("company.deletion"),
    COMPANY_MERGE("company.merge"),

    // Deal Events
    DEAL_CREATION("deal.creation"),
    DEAL_PROPERTY_CHANGE("deal.propertyChange"),
    DEAL_DELETION("deal.deletion"),

    // Line Item Events
    LINE_ITEM_CREATION("line_item.creation"),
    LINE_ITEM_PROPERTY_CHANGE("line_item.propertyChange"),
    LINE_ITEM_DELETION("line_item.deletion");

    private final String value;

    EventType(String value) {
        this.value = value;
    }
}
