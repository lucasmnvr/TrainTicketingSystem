package com.trainticketing.app.dto;

import java.time.LocalDateTime;
import java.util.List;

public class RouteResponseDTO
{
    private List<SegmentDTO> segments;
    private String description;
    private boolean hasChangeover;
    public RouteResponseDTO() {}
    public RouteResponseDTO(String description, boolean hasChangeover)
    {
        this.description = description;
        this.hasChangeover = hasChangeover;
    }
    public String getDescription() { return description; }
    public boolean hasChangeover() { return hasChangeover; }
    public List<SegmentDTO> getSegments() { return segments; }
    public void setSegments(List<SegmentDTO> segments) { this.segments = segments; }
    public void setDescription(String description) { this.description = description; }
    public void setHasChangeover(boolean hasChangeover) { this.hasChangeover = hasChangeover; }
}
