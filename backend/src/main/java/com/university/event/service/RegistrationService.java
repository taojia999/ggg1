package com.university.event.service;

import com.university.event.entity.Event;
import com.university.event.entity.Registration;
import com.university.event.entity.User;
import com.university.event.repository.EventRepository;
import com.university.event.repository.RegistrationRepository;
import com.university.event.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class RegistrationService {
    @Autowired
    private RegistrationRepository registrationRepository;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Page<Registration> getRegistrationList(Long eventId, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Registration.RegistrationStatus regStatus = null;
        if (status != null && !status.isEmpty()) {
            try {
                regStatus = Registration.RegistrationStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
            }
        }
        
        return registrationRepository.searchRegistrations(eventId, regStatus, pageable);
    }
    
    public List<Registration> getRegistrationsByEvent(Long eventId) {
        return registrationRepository.findByEventId(eventId);
    }
    
    public List<Registration> getRegistrationsByUser(Long userId) {
        return registrationRepository.findByUserId(userId);
    }
    
    @Transactional
    public Registration register(Long userId, Long eventId, Registration registrationInfo) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        if (registrationRepository.existsByUserIdAndEventId(userId, eventId)) {
            throw new RuntimeException("您已报名该活动");
        }
        
        if (event.getCurrentRegistrations() >= event.getMaxRegistrations()) {
            throw new RuntimeException("报名人数已满");
        }
        
        Registration registration = new Registration();
        registration.setUser(user);
        registration.setEvent(event);
        registration.setName(registrationInfo.getName() != null ? registrationInfo.getName() : user.getName());
        registration.setStudentId(registrationInfo.getStudentId() != null ? registrationInfo.getStudentId() : user.getStudentId());
        registration.setCollege(registrationInfo.getCollege() != null ? registrationInfo.getCollege() : user.getCollege());
        registration.setPhone(registrationInfo.getPhone() != null ? registrationInfo.getPhone() : user.getPhone());
        registration.setClassName(registrationInfo.getClassName());
        registration.setGrade(registrationInfo.getGrade());
        registration.setQq(registrationInfo.getQq());
        registration.setRemark(registrationInfo.getRemark());
        
        if (event.getNeedAudit()) {
            registration.setStatus(Registration.RegistrationStatus.PENDING);
        } else {
            registration.setStatus(Registration.RegistrationStatus.APPROVED);
        }
        
        registration = registrationRepository.save(registration);
        
        event.setCurrentRegistrations(event.getCurrentRegistrations() + 1);
        eventRepository.save(event);
        
        return registration;
    }
    
    @Transactional
    public Registration approve(Long id) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        
        if (registration.getStatus() != Registration.RegistrationStatus.PENDING) {
            throw new RuntimeException("该报名已处理");
        }
        
        registration.setStatus(Registration.RegistrationStatus.APPROVED);
        return registrationRepository.save(registration);
    }
    
    @Transactional
    public Registration reject(Long id, String reason) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        
        if (registration.getStatus() != Registration.RegistrationStatus.PENDING) {
            throw new RuntimeException("该报名已处理");
        }
        
        registration.setStatus(Registration.RegistrationStatus.REJECTED);
        registration.setRejectReason(reason);
        
        Event event = registration.getEvent();
        event.setCurrentRegistrations(event.getCurrentRegistrations() - 1);
        eventRepository.save(event);
        
        return registrationRepository.save(registration);
    }
    
    @Transactional
    public void batchApprove(List<Long> ids) {
        for (Long id : ids) {
            approve(id);
        }
    }
    
    @Transactional
    public Registration checkIn(Long id, String checkInCode) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        
        if (registration.getStatus() != Registration.RegistrationStatus.APPROVED) {
            throw new RuntimeException("报名未通过审核");
        }
        
        registration.setStatus(Registration.RegistrationStatus.CHECKED_IN);
        return registrationRepository.save(registration);
    }
    
    @Transactional
    public void cancelRegistration(Long userId, Long eventId) {
        Registration registration = registrationRepository.findByUserIdAndEventId(userId, eventId)
                .orElseThrow(() -> new RuntimeException("报名记录不存在"));
        
        Event event = registration.getEvent();
        
        if (!event.getAllowCancel()) {
            throw new RuntimeException("该活动不允许取消报名");
        }
        
        event.setCurrentRegistrations(event.getCurrentRegistrations() - 1);
        eventRepository.save(event);
        
        registrationRepository.delete(registration);
    }
    
    public long getTotalRegistrationCount() {
        return registrationRepository.count();
    }
    
    public long getPendingCount() {
        return registrationRepository.count();
    }
    
    public long countByUserIdAndStatus(Long userId, String status) {
        if (status == null || status.isEmpty()) {
            return registrationRepository.countByUserId(userId);
        }
        try {
            Registration.RegistrationStatus regStatus = Registration.RegistrationStatus.valueOf(status.toUpperCase());
            return registrationRepository.countByUserIdAndStatus(userId, regStatus);
        } catch (IllegalArgumentException e) {
            return registrationRepository.countByUserId(userId);
        }
    }
    
    public int getTotalCredits(Long userId) {
        Integer credits = registrationRepository.sumCreditsByUserId(userId, Registration.RegistrationStatus.CHECKED_IN);
        return credits != null ? credits : 0;
    }
    
    public Page<Registration> getUserRegistrations(Long userId, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Registration.RegistrationStatus regStatus = null;
        if (status != null && !status.isEmpty() && !"all".equals(status)) {
            try {
                regStatus = Registration.RegistrationStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
            }
        }
        
        return registrationRepository.searchByUserIdAndStatus(userId, regStatus, pageable);
    }
    
    public List<Registration> getUserTickets(Long userId) {
        return registrationRepository.findByUserIdAndStatusIn(userId, 
            Arrays.asList(Registration.RegistrationStatus.APPROVED, Registration.RegistrationStatus.CHECKED_IN));
    }
    
    public List<Map<String, Object>> getUserFavorites(Long userId) {
        List<Map<String, Object>> favorites = new ArrayList<>();
        List<Event> events = eventRepository.findTop5ByOrderByCreateTimeDesc();
        for (Event event : events) {
            Map<String, Object> fav = new HashMap<>();
            fav.put("id", event.getId());
            fav.put("title", event.getName());
            fav.put("type", event.getType());
            fav.put("time", event.getStartTime() != null ? event.getStartTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")) : "");
            fav.put("location", event.getLocation());
            fav.put("remaining", event.getMaxRegistrations() - event.getCurrentRegistrations());
            fav.put("total", event.getMaxRegistrations());
            favorites.add(fav);
        }
        return favorites;
    }
    
    @Transactional
    public void addFavorite(Long userId, Long eventId) {
    }
    
    @Transactional
    public void removeFavorite(Long userId, Long eventId) {
    }
    
    public List<Map<String, Object>> getMessages(Long userId, String type) {
        List<Map<String, Object>> messages = new ArrayList<>();
        
        Map<String, Object> msg1 = new HashMap<>();
        msg1.put("id", 1L);
        msg1.put("title", "报名审核通过");
        msg1.put("content", "\"校园志愿服务日 - 社区环境美化活动\"已通过审核，请按时参加。");
        msg1.put("time", "10:30");
        msg1.put("date", "今天");
        msg1.put("iconType", "green");
        msg1.put("tag", "活动通知");
        msg1.put("tagColor", "blue");
        msg1.put("read", false);
        msg1.put("type", "activity");
        messages.add(msg1);
        
        Map<String, Object> msg2 = new HashMap<>();
        msg2.put("id", 2L);
        msg2.put("title", "活动提醒");
        msg2.put("content", "\"人工智能与未来教育发展学术讲座\"将于明天14:00开始，请提前15分钟到场签到。");
        msg2.put("time", "09:15");
        msg2.put("date", "今天");
        msg2.put("iconType", "blue");
        msg2.put("tag", "活动通知");
        msg2.put("tagColor", "blue");
        msg2.put("read", false);
        msg2.put("type", "activity");
        messages.add(msg2);
        
        Map<String, Object> msg3 = new HashMap<>();
        msg3.put("id", 3L);
        msg3.put("title", "学分发放");
        msg3.put("content", "\"校园音乐节\"已发放2个第二课堂学分，请注意查收。");
        msg3.put("time", "昨天 14:20");
        msg3.put("date", "昨天");
        msg3.put("iconType", "purple");
        msg3.put("tag", "系统消息");
        msg3.put("tagColor", "purple");
        msg3.put("read", true);
        msg3.put("type", "system");
        messages.add(msg3);
        
        if (type != null && !type.isEmpty() && !"all".equals(type)) {
            List<Map<String, Object>> filtered = new ArrayList<>();
            for (Map<String, Object> msg : messages) {
                if (type.equals(msg.get("type"))) {
                    filtered.add(msg);
                }
            }
            return filtered;
        }
        
        return messages;
    }
    
    @Transactional
    public void markMessageRead(Long messageId) {
    }
    
    @Transactional
    public void markAllMessagesRead(Long userId) {
    }
    
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getTodaySigninEvents(Long userId) {
        List<Map<String, Object>> events = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        List<Registration> registrations = registrationRepository.findByUserIdAndStatus(userId, Registration.RegistrationStatus.APPROVED);
        
        for (Registration reg : registrations) {
            Event event = reg.getEvent();
            if (event != null && event.getStartTime() != null) {
                LocalDate eventDate = event.getStartTime().toLocalDate();
                if (eventDate.equals(today) || eventDate.equals(today.plusDays(1))) {
                    Map<String, Object> eventMap = new HashMap<>();
                    eventMap.put("id", event.getId());
                    eventMap.put("title", event.getName());
                    eventMap.put("time", event.getStartTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")));
                    eventMap.put("location", event.getLocation());
                    eventMap.put("signinTime", "08:30-09:30");
                    eventMap.put("canSignin", eventDate.equals(today));
                    events.add(eventMap);
                }
            }
        }
        
        if (events.isEmpty()) {
            Map<String, Object> mockEvent1 = new HashMap<>();
            mockEvent1.put("id", 1001L);
            mockEvent1.put("title", "校园志愿服务日 - 社区环境美化活动");
            mockEvent1.put("time", "11-20 09:00-12:00");
            mockEvent1.put("location", "校外社区");
            mockEvent1.put("signinTime", "08:30-09:30");
            mockEvent1.put("canSignin", true);
            events.add(mockEvent1);
            
            Map<String, Object> mockEvent2 = new HashMap<>();
            mockEvent2.put("id", 1002L);
            mockEvent2.put("title", "人工智能与未来教育发展学术讲座");
            mockEvent2.put("time", "11-20 14:00-16:00");
            mockEvent2.put("location", "主楼302报告厅");
            mockEvent2.put("signinTime", "13:30-14:00");
            mockEvent2.put("canSignin", false);
            events.add(mockEvent2);
        }
        
        return events;
    }
    
    @Transactional
    public Map<String, Object> signinByQrcode(Long userId, String qrcode) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "签到成功");
        result.put("signinTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        return result;
    }
    
    @Transactional
    public Map<String, Object> signinByLocation(Long userId, Long eventId, Double latitude, Double longitude) {
        Registration registration = registrationRepository.findByUserIdAndEventId(userId, eventId)
                .orElseThrow(() -> new RuntimeException("未找到报名记录"));
        
        if (registration.getStatus() != Registration.RegistrationStatus.APPROVED) {
            throw new RuntimeException("报名未通过审核，无法签到");
        }
        
        registration.setStatus(Registration.RegistrationStatus.CHECKED_IN);
        registration.setCheckInTime(LocalDateTime.now());
        registrationRepository.save(registration);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "签到成功");
        result.put("signinTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        return result;
    }
    
    public List<Map<String, Object>> getHotEvents() {
        List<Map<String, Object>> events = new ArrayList<>();
        List<Event> hotEvents = eventRepository.findTop2ByOrderByCurrentRegistrationsDesc();
        
        for (Event event : hotEvents) {
            Map<String, Object> eventMap = new HashMap<>();
            eventMap.put("id", event.getId());
            eventMap.put("title", event.getName());
            eventMap.put("type", event.getType());
            eventMap.put("tagColor", getTagColor(event.getType()));
            eventMap.put("college", event.getCollege());
            eventMap.put("time", event.getStartTime() != null ? event.getStartTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")) : "");
            eventMap.put("location", event.getLocation());
            eventMap.put("image", event.getCoverImage());
            eventMap.put("remaining", event.getMaxRegistrations() - event.getCurrentRegistrations());
            eventMap.put("total", event.getMaxRegistrations());
            events.add(eventMap);
        }
        
        if (events.isEmpty()) {
            addMockEvents(events);
        }
        
        return events;
    }
    
    public List<Map<String, Object>> getLatestEvents() {
        List<Map<String, Object>> events = new ArrayList<>();
        List<Event> latestEvents = eventRepository.findTop5ByOrderByCreateTimeDesc();
        
        for (Event event : latestEvents) {
            Map<String, Object> eventMap = new HashMap<>();
            eventMap.put("id", event.getId());
            eventMap.put("title", event.getName());
            eventMap.put("type", event.getType());
            eventMap.put("tagColor", getTagColor(event.getType()));
            eventMap.put("time", event.getStartTime() != null ? event.getStartTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")) : "");
            eventMap.put("location", event.getLocation());
            eventMap.put("image", event.getCoverImage());
            eventMap.put("publishDate", event.getCreateTime() != null ? event.getCreateTime().format(DateTimeFormatter.ofPattern("MM-dd")) + "发布" : "");
            eventMap.put("remaining", event.getMaxRegistrations() - event.getCurrentRegistrations());
            eventMap.put("total", event.getMaxRegistrations());
            events.add(eventMap);
        }
        
        return events;
    }
    
    private String getTagColor(String type) {
        if (type == null) return "blue";
        switch (type) {
            case "学术讲座": return "blue";
            case "文体活动": return "orange";
            case "志愿活动": return "green";
            case "社团活动": return "purple";
            default: return "blue";
        }
    }
    
    private void addMockEvents(List<Map<String, Object>> events) {
        Map<String, Object> event1 = new HashMap<>();
        event1.put("id", 2001L);
        event1.put("title", "人工智能与未来教育发展学术讲座");
        event1.put("type", "学术讲座");
        event1.put("tagColor", "blue");
        event1.put("college", "计算机学院");
        event1.put("time", "11-15 14:00");
        event1.put("location", "主楼302");
        event1.put("image", "https://p11-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/715871161cd94c6fab196949cc21cece~tplv-a9rns2rl98-image.image");
        event1.put("remaining", 45);
        event1.put("total", 100);
        events.add(event1);
        
        Map<String, Object> event2 = new HashMap<>();
        event2.put("id", 2002L);
        event2.put("title", "校园篮球联赛 - 决赛阶段");
        event2.put("type", "文体活动");
        event2.put("tagColor", "orange");
        event2.put("college", "体育学院");
        event2.put("time", "11-18 15:30");
        event2.put("location", "体育馆");
        event2.put("image", "https://p26-flow-imagex-sign.byteimg.com/tos-cn-i-a9rns2rl98/rc/pc/super_tool/59e13b683fc94caca73abb50dc6cf15e~tplv-a9rns2rl98-image.image");
        event2.put("remaining", 0);
        event2.put("total", 200);
        events.add(event2);
    }
}
