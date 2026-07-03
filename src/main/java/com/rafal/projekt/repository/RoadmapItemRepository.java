package com.rafal.projekt.repository;

import com.rafal.projekt.domain.RoadmapItem;
import com.rafal.projekt.domain.RoadmapStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapItemRepository extends JpaRepository<RoadmapItem, Long> {

    List<RoadmapItem> findByStatusNotOrderByDueDateAscIdAsc(RoadmapStatus status);
}
