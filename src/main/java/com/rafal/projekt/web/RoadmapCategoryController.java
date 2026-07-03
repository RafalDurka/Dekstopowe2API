package com.rafal.projekt.web;

import com.rafal.projekt.dto.RoadmapCategoryRequest;
import com.rafal.projekt.dto.RoadmapCategoryResponse;
import com.rafal.projekt.service.RoadmapCategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/categories")
public class RoadmapCategoryController {

    private final RoadmapCategoryService categoryService;

    public RoadmapCategoryController(RoadmapCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<RoadmapCategoryResponse> findAll() {
        return categoryService.findAll();
    }

    @PostMapping
    public ResponseEntity<RoadmapCategoryResponse> create(@Valid @RequestBody RoadmapCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }
}
