package com.rafal.projekt.service.impl;

import com.rafal.projekt.domain.RoadmapCategory;
import com.rafal.projekt.domain.RoadmapItem;
import com.rafal.projekt.domain.RoadmapStatus;
import com.rafal.projekt.dto.MoveRoadmapItemRequest;
import com.rafal.projekt.dto.RoadmapItemRequest;
import com.rafal.projekt.repository.RoadmapItemRepository;
import com.rafal.projekt.service.RoadmapCategoryService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoadmapItemServiceImplTest {

    @Mock
    private RoadmapItemRepository itemRepository;

    @Mock
    private RoadmapCategoryService categoryService;

    @InjectMocks
    private RoadmapItemServiceImpl service;

    @Test
    void createShouldPersistItemWithCategory() {
        RoadmapCategory category = category(1L, "Backend");
        RoadmapItemRequest request = new RoadmapItemRequest(
                "Build API",
                "Create the roadmap backend",
                "https://example.com/video",
                LocalDate.of(2026, 7, 10),
                RoadmapStatus.PLANNED,
                2,
                1L);
        RoadmapItem saved = itemFromRequest(request, category, 99L);

        when(categoryService.getEntityById(1L)).thenReturn(category);
        when(itemRepository.save(org.mockito.ArgumentMatchers.any(RoadmapItem.class))).thenReturn(saved);

        var response = service.create(request);

        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.category().id()).isEqualTo(1L);
        verify(itemRepository).save(org.mockito.ArgumentMatchers.any(RoadmapItem.class));
    }

    @Test
    void updateShouldReplaceMutableFields() {
        RoadmapCategory category = category(1L, "Backend");
        RoadmapCategory newCategory = category(2L, "Frontend");
        RoadmapItem existing = new RoadmapItem();
        existing.setId(7L);
        existing.setTitle("Old");
        existing.setDescription("Old desc");
        existing.setCategory(category);
        existing.setStatus(RoadmapStatus.IDEA);
        existing.setPriority(3);

        RoadmapItemRequest request = new RoadmapItemRequest(
                "New title",
                "New desc",
                null,
                null,
                RoadmapStatus.DONE,
                5,
                2L);

        when(itemRepository.findById(7L)).thenReturn(java.util.Optional.of(existing));
        when(categoryService.getEntityById(2L)).thenReturn(newCategory);
        when(itemRepository.save(existing)).thenReturn(existing);

        var response = service.update(7L, request);

        assertThat(response.title()).isEqualTo("New title");
        assertThat(response.status()).isEqualTo(RoadmapStatus.DONE);
        assertThat(response.category().id()).isEqualTo(2L);
    }

    @Test
    void moveShouldChangeCategoryOnly() {
        RoadmapCategory current = category(1L, "Backend");
        RoadmapCategory target = category(2L, "Testing");
        RoadmapItem existing = new RoadmapItem();
        existing.setId(7L);
        existing.setTitle("Roadmap item");
        existing.setDescription("Desc");
        existing.setCategory(current);
        existing.setStatus(RoadmapStatus.IN_PROGRESS);
        existing.setPriority(3);

        when(itemRepository.findById(7L)).thenReturn(java.util.Optional.of(existing));
        when(categoryService.getEntityById(2L)).thenReturn(target);
        when(itemRepository.save(existing)).thenReturn(existing);

        var response = service.move(7L, new MoveRoadmapItemRequest(2L));

        assertThat(response.category().id()).isEqualTo(2L);
        assertThat(response.title()).isEqualTo("Roadmap item");
    }

    @Test
    void findIncompleteShouldReturnNonDoneItems() {
        RoadmapCategory category = category(1L, "Backend");
        RoadmapItem item = new RoadmapItem();
        item.setId(1L);
        item.setTitle("Item");
        item.setDescription("Desc");
        item.setCategory(category);
        item.setStatus(RoadmapStatus.PLANNED);
        item.setPriority(2);

        when(itemRepository.findByStatusNotOrderByDueDateAscIdAsc(RoadmapStatus.DONE)).thenReturn(List.of(item));

        var results = service.findIncomplete();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).status()).isEqualTo(RoadmapStatus.PLANNED);
    }

    private RoadmapCategory category(Long id, String name) {
        RoadmapCategory category = new RoadmapCategory();
        category.setId(id);
        category.setName(name);
        category.setDescription(name + " desc");
        return category;
    }

    private RoadmapItem itemFromRequest(RoadmapItemRequest request, RoadmapCategory category, Long id) {
        RoadmapItem item = new RoadmapItem();
        item.setId(id);
        item.setTitle(request.title());
        item.setDescription(request.description());
        item.setResourceUrl(request.resourceUrl());
        item.setDueDate(request.dueDate());
        item.setStatus(request.status());
        item.setPriority(request.priority());
        item.setCategory(category);
        return item;
    }
}
