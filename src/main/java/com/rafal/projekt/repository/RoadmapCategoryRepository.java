package com.rafal.projekt.repository;

import com.rafal.projekt.domain.RoadmapCategory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapCategoryRepository extends JpaRepository<RoadmapCategory, Long> {

    Optional<RoadmapCategory> findByNameIgnoreCase(String name);
}
