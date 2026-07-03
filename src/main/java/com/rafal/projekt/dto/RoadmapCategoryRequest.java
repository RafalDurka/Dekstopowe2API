package com.rafal.projekt.dto;

import jakarta.validation.constraints.NotBlank;

public record RoadmapCategoryRequest(
        @NotBlank String name,
        @NotBlank String description) {
}
