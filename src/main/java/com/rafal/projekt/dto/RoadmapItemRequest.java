package com.rafal.projekt.dto;

import com.rafal.projekt.domain.RoadmapStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RoadmapItemRequest(
        @NotBlank String title,
        @NotBlank String description,
        String resourceUrl,
        LocalDate dueDate,
        @NotNull RoadmapStatus status,
        @NotNull @Min(1) @Max(5) Integer priority,
        @NotNull Long categoryId) {
}
