package org.lab333.dto;
import java.util.UUID;

// for reading collection dto with minimal display
public record BagLineSummaryDto(UUID id, String name, int debutYear) {}