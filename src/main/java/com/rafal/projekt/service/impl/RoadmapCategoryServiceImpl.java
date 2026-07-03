package com.rafal.projekt.service.impl;

import com.rafal.projekt.domain.RoadmapCategory;
import com.rafal.projekt.dto.RoadmapCategoryRequest;
import com.rafal.projekt.dto.RoadmapCategoryResponse;
import com.rafal.projekt.exception.ResourceNotFoundException;
import com.rafal.projekt.repository.RoadmapCategoryRepository;
import com.rafal.projekt.service.RoadmapCategoryService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RoadmapCategoryServiceImpl implements RoadmapCategoryService {

    private final RoadmapCategoryRepository categoryRepository;

    public RoadmapCategoryServiceImpl(RoadmapCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<RoadmapCategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public RoadmapCategoryResponse create(RoadmapCategoryRequest request) {
        RoadmapCategory category = new RoadmapCategory();
        category.setName(request.name());
        category.setDescription(request.description());
        return toResponse(categoryRepository.save(category));
    }

    @Override
    public RoadmapCategoryResponse getById(Long id) {
        return toResponse(findCategory(id));
    }

    @Override
    public RoadmapCategory getEntityById(Long id) {
        return findCategory(id);
    }

    public RoadmapCategory findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private RoadmapCategoryResponse toResponse(RoadmapCategory category) {
        return new RoadmapCategoryResponse(category.getId(), category.getName(), category.getDescription());
    }
}
