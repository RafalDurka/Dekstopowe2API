package com.rafal.projekt.service.impl;

import com.rafal.projekt.domain.RoadmapCategory;
import com.rafal.projekt.domain.RoadmapItem;
import com.rafal.projekt.domain.RoadmapStatus;
import com.rafal.projekt.dto.MoveRoadmapItemRequest;
import com.rafal.projekt.dto.RoadmapCategoryResponse;
import com.rafal.projekt.dto.RoadmapItemRequest;
import com.rafal.projekt.dto.RoadmapItemResponse;
import com.rafal.projekt.exception.ResourceNotFoundException;
import com.rafal.projekt.repository.RoadmapItemRepository;
import com.rafal.projekt.service.RoadmapCategoryService;
import com.rafal.projekt.service.RoadmapItemService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RoadmapItemServiceImpl implements RoadmapItemService {

    private final RoadmapItemRepository itemRepository;
    private final RoadmapCategoryService categoryService;

    public RoadmapItemServiceImpl(RoadmapItemRepository itemRepository, RoadmapCategoryService categoryService) {
        this.itemRepository = itemRepository;
        this.categoryService = categoryService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoadmapItemResponse> findAll() {
        return itemRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoadmapItemResponse> findIncomplete() {
        return itemRepository.findByStatusNotOrderByDueDateAscIdAsc(RoadmapStatus.DONE).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoadmapItemResponse getById(Long id) {
        return toResponse(findItem(id));
    }

    @Override
    public RoadmapItemResponse create(RoadmapItemRequest request) {
        RoadmapItem item = new RoadmapItem();
        applyRequest(item, request);
        return toResponse(itemRepository.save(item));
    }

    @Override
    public RoadmapItemResponse update(Long id, RoadmapItemRequest request) {
        RoadmapItem item = findItem(id);
        applyRequest(item, request);
        return toResponse(itemRepository.save(item));
    }

    @Override
    public void delete(Long id) {
        RoadmapItem item = findItem(id);
        itemRepository.delete(item);
    }

    @Override
    public RoadmapItemResponse move(Long id, MoveRoadmapItemRequest request) {
        RoadmapItem item = findItem(id);
        RoadmapCategory category = categoryService.getEntityById(request.categoryId());
        item.setCategory(category);
        return toResponse(itemRepository.save(item));
    }

    private RoadmapItem findItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap item not found: " + id));
    }

    private void applyRequest(RoadmapItem item, RoadmapItemRequest request) {
        item.setTitle(request.title());
        item.setDescription(request.description());
        item.setResourceUrl(request.resourceUrl());
        item.setDueDate(request.dueDate());
        item.setStatus(request.status());
        item.setPriority(request.priority());
        item.setCategory(categoryService.getEntityById(request.categoryId()));
    }

    private RoadmapItemResponse toResponse(RoadmapItem item) {
        RoadmapCategory category = item.getCategory();
        RoadmapCategoryResponse categoryResponse = new RoadmapCategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription());
        return new RoadmapItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getResourceUrl(),
                item.getDueDate(),
                item.getStatus(),
                item.getPriority(),
                categoryResponse);
    }
}
