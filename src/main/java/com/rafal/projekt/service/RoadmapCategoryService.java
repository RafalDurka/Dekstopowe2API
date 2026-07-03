package com.rafal.projekt.service;

import com.rafal.projekt.domain.RoadmapCategory;
import com.rafal.projekt.dto.RoadmapCategoryRequest;
import com.rafal.projekt.dto.RoadmapCategoryResponse;
import java.util.List;

public interface RoadmapCategoryService {

    List<RoadmapCategoryResponse> findAll();

    RoadmapCategoryResponse create(RoadmapCategoryRequest request);

    RoadmapCategoryResponse getById(Long id);

    RoadmapCategory getEntityById(Long id);
}
