package com.rafal.projekt.web;

import com.rafal.projekt.dto.MoveRoadmapItemRequest;
import com.rafal.projekt.dto.RoadmapItemRequest;
import com.rafal.projekt.dto.RoadmapItemResponse;
import com.rafal.projekt.service.RoadmapItemService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roadmap-items")
public class RoadmapItemController {

    private final RoadmapItemService itemService;

    public RoadmapItemController(RoadmapItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<RoadmapItemResponse> findAll() {
        return itemService.findAll();
    }

    @GetMapping("/incomplete")
    public List<RoadmapItemResponse> findIncomplete() {
        return itemService.findIncomplete();
    }

    @GetMapping("/{id}")
    public RoadmapItemResponse getById(@PathVariable Long id) {
        return itemService.getById(id);
    }

    @PostMapping
    public ResponseEntity<RoadmapItemResponse> create(@Valid @RequestBody RoadmapItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(itemService.create(request));
    }

    @PutMapping("/{id}")
    public RoadmapItemResponse update(@PathVariable Long id, @Valid @RequestBody RoadmapItemRequest request) {
        return itemService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/move")
    public RoadmapItemResponse move(@PathVariable Long id, @Valid @RequestBody MoveRoadmapItemRequest request) {
        return itemService.move(id, request);
    }
}
