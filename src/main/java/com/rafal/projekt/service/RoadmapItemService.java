package com.rafal.projekt.service;

import com.rafal.projekt.dto.MoveRoadmapItemRequest;
import com.rafal.projekt.dto.RoadmapItemRequest;
import com.rafal.projekt.dto.RoadmapItemResponse;
import java.util.List;

public interface RoadmapItemService {

    List<RoadmapItemResponse> findAll();

    List<RoadmapItemResponse> findIncomplete();

    RoadmapItemResponse getById(Long id);

    RoadmapItemResponse create(RoadmapItemRequest request);

    RoadmapItemResponse update(Long id, RoadmapItemRequest request);

    void delete(Long id);

    RoadmapItemResponse move(Long id, MoveRoadmapItemRequest request);
}
