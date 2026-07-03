package com.rafal.projekt.dto;

import com.rafal.projekt.domain.RoadmapStatus;
import java.time.LocalDate;

public record RoadmapItemResponse(
        Long id,
        String title,
        String description,
        String resourceUrl,
        LocalDate dueDate,
        RoadmapStatus status,
        Integer priority,
        RoadmapCategoryResponse category) {
}
