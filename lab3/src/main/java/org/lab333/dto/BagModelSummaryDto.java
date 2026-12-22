package org.lab333.dto;
import java.util.UUID;

// listing dto in collection
public record BagModelSummaryDto(
        UUID id,
        String leather,
        String color,
        double priceEur
) {}