package org.lab333.dto;
import java.util.UUID;

// single entity read, contains all bagline attributes
public record BagLineReadDto(UUID id, String name, String inspirator, int debutYear) {}