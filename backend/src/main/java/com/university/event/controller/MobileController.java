package com.university.event.controller;

import com.university.event.dto.ApiResponse;
import com.university.event.entity.Registration;
import com.university.event.entity.User;
import com.university.event.service.RegistrationService;
import com.university.event.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mobile")
public class MobileController {
    @Autowired
    private RegistrationService registrationService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/user/stats")
    public ApiResponse<Map<String, Object>> getUserStats(@RequestParam Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("registered", registrationService.countByUserIdAndStatus(userId, null));
        stats.put("participated", registrationService.countByUserIdAndStatus(userId, "SIGNED"));
        stats.put("credits", registrationService.getTotalCredits(userId));
        stats.put("favorites", 5);
        return ApiResponse.success(stats);
    }
    
    @GetMapping("/user/registrations")
    public ApiResponse<Page<Registration>> getUserRegistrations(
            @RequestParam Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Registration> registrations = registrationService.getUserRegistrations(userId, status, page, size);
        return ApiResponse.success(registrations);
    }
    
    @GetMapping("/user/tickets")
    public ApiResponse<List<Registration>> getUserTickets(@RequestParam Long userId) {
        List<Registration> tickets = registrationService.getUserTickets(userId);
        return ApiResponse.success(tickets);
    }
    
    @GetMapping("/user/favorites")
    public ApiResponse<List<Map<String, Object>>> getUserFavorites(@RequestParam Long userId) {
        List<Map<String, Object>> favorites = registrationService.getUserFavorites(userId);
        return ApiResponse.success(favorites);
    }
    
    @PostMapping("/user/favorites/{eventId}")
    public ApiResponse<Void> addFavorite(@RequestParam Long userId, @PathVariable Long eventId) {
        registrationService.addFavorite(userId, eventId);
        return ApiResponse.success("收藏成功", null);
    }
    
    @DeleteMapping("/user/favorites/{eventId}")
    public ApiResponse<Void> removeFavorite(@RequestParam Long userId, @PathVariable Long eventId) {
        registrationService.removeFavorite(userId, eventId);
        return ApiResponse.success("取消收藏", null);
    }
    
    @GetMapping("/messages")
    public ApiResponse<List<Map<String, Object>>> getMessages(
            @RequestParam Long userId,
            @RequestParam(required = false) String type) {
        List<Map<String, Object>> messages = registrationService.getMessages(userId, type);
        return ApiResponse.success(messages);
    }
    
    @PostMapping("/messages/{id}/read")
    public ApiResponse<Void> markMessageRead(@PathVariable Long id) {
        registrationService.markMessageRead(id);
        return ApiResponse.success(null);
    }
    
    @PostMapping("/messages/read-all")
    public ApiResponse<Void> markAllMessagesRead(@RequestParam Long userId) {
        registrationService.markAllMessagesRead(userId);
        return ApiResponse.success("已全部标记为已读", null);
    }
    
    @GetMapping("/signin/today")
    public ApiResponse<List<Map<String, Object>>> getTodaySigninEvents(@RequestParam Long userId) {
        List<Map<String, Object>> events = registrationService.getTodaySigninEvents(userId);
        return ApiResponse.success(events);
    }
    
    @PostMapping("/signin/qrcode")
    public ApiResponse<Map<String, Object>> signinByQrcode(
            @RequestParam Long userId,
            @RequestParam String qrcode) {
        Map<String, Object> result = registrationService.signinByQrcode(userId, qrcode);
        return ApiResponse.success("签到成功", result);
    }
    
    @PostMapping("/signin/location")
    public ApiResponse<Map<String, Object>> signinByLocation(
            @RequestParam Long userId,
            @RequestParam Long eventId,
            @RequestParam Double latitude,
            @RequestParam Double longitude) {
        Map<String, Object> result = registrationService.signinByLocation(userId, eventId, latitude, longitude);
        return ApiResponse.success("签到成功", result);
    }
    
    @GetMapping("/events/hot")
    public ApiResponse<List<Map<String, Object>>> getHotEvents() {
        List<Map<String, Object>> events = registrationService.getHotEvents();
        return ApiResponse.success(events);
    }
    
    @GetMapping("/events/latest")
    public ApiResponse<List<Map<String, Object>>> getLatestEvents() {
        List<Map<String, Object>> events = registrationService.getLatestEvents();
        return ApiResponse.success(events);
    }
}
