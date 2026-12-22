package org.lab333.dto;

// holds only client-editable fields (no id or children), for create/update
public record BagLineSaveDto(String name, String inspirator, int debutYear) {}
