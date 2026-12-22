package org.lab333.dto;
import java.util.UUID;

// full read of a single bag model entity
public record BagModelReadDto(
        UUID id,
        UUID bagLineId,
        String leather,
        String hardwareType,
        int sizeCm,
        double priceEur,
        String color
) {}