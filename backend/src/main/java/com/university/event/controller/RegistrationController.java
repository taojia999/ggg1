package com.university.event.controller;

import com.university.event.dto.ApiResponse;
import com.university.event.entity.Registration;
import com.university.event.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {
    @Autowired
    private RegistrationService registrationService;
    
    @GetMapping
    public ApiResponse<Page<Registration>> getRegistrationList(
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Registration> registrations = registrationService.getRegistrationList(eventId, status, page, size);
        return ApiResponse.success(registrations);
    }
    
    @GetMapping("/event/{eventId}")
    public ApiResponse<List<Registration>> getRegistrationsByEvent(@PathVariable Long eventId) {
        List<Registration> registrations = registrationService.getRegistrationsByEvent(eventId);
        return ApiResponse.success(registrations);
    }
    
    @PostMapping
    public ApiResponse<Registration> register(
            @RequestParam Long userId,
            @RequestParam Long eventId,
            @RequestBody Registration registrationInfo) {
        Registration registration = registrationService.register(userId, eventId, registrationInfo);
        return ApiResponse.success("报名成功", registration);
    }
    
    @PostMapping("/{id}/approve")
    public ApiResponse<Registration> approve(@PathVariable Long id) {
        Registration registration = registrationService.approve(id);
        return ApiResponse.success("审核通过", registration);
    }
    
    @PostMapping("/{id}/reject")
    public ApiResponse<Registration> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        Registration registration = registrationService.reject(id, reason);
        return ApiResponse.success("已拒绝", registration);
    }
    
    @PostMapping("/batch-approve")
    public ApiResponse<Void> batchApprove(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        registrationService.batchApprove(ids);
        return ApiResponse.success("批量审核成功", null);
    }
    
    @PostMapping("/{id}/check-in")
    public ApiResponse<Registration> checkIn(@PathVariable Long id, @RequestParam(required = false) String checkInCode) {
        Registration registration = registrationService.checkIn(id, checkInCode);
        return ApiResponse.success("签到成功", registration);
    }
    
    @DeleteMapping
    public ApiResponse<Void> cancelRegistration(@RequestParam Long userId, @RequestParam Long eventId) {
        registrationService.cancelRegistration(userId, eventId);
        return ApiResponse.success("取消报名成功", null);
    }
}
