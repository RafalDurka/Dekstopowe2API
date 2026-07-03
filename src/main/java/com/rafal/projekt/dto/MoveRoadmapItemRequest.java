package com.rafal.projekt.dto;

import jakarta.validation.constraints.NotNull;

public record MoveRoadmapItemRequest(@NotNull Long categoryId) {
}
