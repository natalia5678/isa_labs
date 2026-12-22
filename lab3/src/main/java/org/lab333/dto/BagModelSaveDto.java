package org.lab333.dto;

// omits id and bagline; come from url path
public record BagModelSaveDto(
        String leather,
        String hardwareType,
        int sizeCm,
        double priceEur,
        String color
) {}