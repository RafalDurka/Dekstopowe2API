package com.rafal.projekt.config;

import com.rafal.projekt.domain.RoadmapCategory;
import com.rafal.projekt.domain.RoadmapItem;
import com.rafal.projekt.domain.RoadmapStatus;
import com.rafal.projekt.repository.RoadmapCategoryRepository;
import com.rafal.projekt.repository.RoadmapItemRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoadmapCategoryRepository categoryRepository;
    private final RoadmapItemRepository itemRepository;

    public DataInitializer(RoadmapCategoryRepository categoryRepository, RoadmapItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0 || itemRepository.count() > 0) {
            return;
        }

        RoadmapCategory backend = createCategory("Backend", "API, logika biznesowa i integracje");
        RoadmapCategory frontend = createCategory("Frontend", "Widoki, UX i responsywność");
        RoadmapCategory learning = createCategory("Nauka", "Materiały, kursy i notatki");

        categoryRepository.save(backend);
        categoryRepository.save(frontend);
        categoryRepository.save(learning);

        itemRepository.save(createItem("Spring Boot CRUD", "Zbuduj backend aplikacji roadmap API", backend, RoadmapStatus.IN_PROGRESS, 1, LocalDate.now().plusDays(7)));
        itemRepository.save(createItem("Swagger UI", "Dodaj dokumentację OpenAPI", backend, RoadmapStatus.PLANNED, 2, LocalDate.now().plusDays(3)));
        itemRepository.save(createItem("Widok panelu", "Przygotuj prosty panel do zarządzania kartami", frontend, RoadmapStatus.IDEA, 3, null));
    }

    private RoadmapCategory createCategory(String name, String description) {
        RoadmapCategory category = new RoadmapCategory();
        category.setName(name);
        category.setDescription(description);
        return category;
    }

    private RoadmapItem createItem(String title, String description, RoadmapCategory category, RoadmapStatus status, Integer priority, LocalDate dueDate) {
        RoadmapItem item = new RoadmapItem();
        item.setTitle(title);
        item.setDescription(description);
        item.setCategory(category);
        item.setStatus(status);
        item.setPriority(priority);
        item.setDueDate(dueDate);
        return item;
    }
}
