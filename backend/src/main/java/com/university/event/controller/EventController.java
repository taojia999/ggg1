package com.university.event.controller;

import com.university.event.dto.ApiResponse;
import com.university.event.entity.Event;
import com.university.event.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class EventController {
    @Autowired
    private EventService eventService;
    
    @GetMapping
    public ApiResponse<Page<Event>> getEventList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Event> events = eventService.getEventList(status, type, college, keyword, page, size);
        return ApiResponse.success(events);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Event> getEventById(@PathVariable Long id) {
        Event event = eventService.getEventById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        return ApiResponse.success(event);
    }
    
    @PostMapping
    public ApiResponse<Event> createEvent(@RequestBody Event event) {
        Event created = eventService.createEvent(event);
        return ApiResponse.success("创建成功", created);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Event> updateEvent(@PathVariable Long id, @RequestBody Event event) {
        Event updated = eventService.updateEvent(id, event);
        return ApiResponse.success("更新成功", updated);
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ApiResponse.success("删除成功", null);
    }
    
    @PostMapping("/{id}/publish")
    public ApiResponse<Event> publishEvent(@PathVariable Long id) {
        Event event = eventService.publishEvent(id);
        return ApiResponse.success("发布成功", event);
    }
    
    @PostMapping("/{id}/cancel")
    public ApiResponse<Event> cancelEvent(@PathVariable Long id) {
        Event event = eventService.cancelEvent(id);
        return ApiResponse.success("取消成功", event);
    }
    
    @GetMapping("/{id}/stats")
    public ApiResponse<Map<String, Object>> getEventStats(@PathVariable Long id) {
        Map<String, Object> stats = eventService.getEventStats(id);
        return ApiResponse.success(stats);
    }
    
    @GetMapping("/recent")
    public ApiResponse<List<Event>> getRecentEvents() {
        List<Event> events = eventService.getRecentEvents();
        return ApiResponse.success(events);
    }
}
