package com.university.event.service;

import com.university.event.entity.Event;
import com.university.event.entity.Registration;
import com.university.event.repository.EventRepository;
import com.university.event.repository.RegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EventService {
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private RegistrationRepository registrationRepository;
    
    public Page<Event> getEventList(String status, String type, String college, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Event.EventStatus eventStatus = null;
        if (status != null && !status.isEmpty()) {
            try {
                eventStatus = Event.EventStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
            }
        }
        
        return eventRepository.searchEvents(eventStatus, type, college, keyword, pageable);
    }
    
    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }
    
    @Transactional
    public Event createEvent(Event event) {
        event.setCurrentRegistrations(0);
        event.setStatus(Event.EventStatus.PENDING);
        return eventRepository.save(event);
    }
    
    @Transactional
    public Event updateEvent(Long id, Event eventDetails) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        event.setName(eventDetails.getName());
        event.setType(eventDetails.getType());
        event.setCollege(eventDetails.getCollege());
        event.setDescription(eventDetails.getDescription());
        event.setRegistrationStartTime(eventDetails.getRegistrationStartTime());
        event.setRegistrationEndTime(eventDetails.getRegistrationEndTime());
        event.setStartTime(eventDetails.getStartTime());
        event.setEndTime(eventDetails.getEndTime());
        event.setLocation(eventDetails.getLocation());
        event.setAddress(eventDetails.getAddress());
        event.setMaxRegistrations(eventDetails.getMaxRegistrations());
        event.setManagerName(eventDetails.getManagerName());
        event.setManagerPhone(eventDetails.getManagerPhone());
        event.setManagerEmail(eventDetails.getManagerEmail());
        
        return eventRepository.save(event);
    }
    
    @Transactional
    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        if (event.getStatus() == Event.EventStatus.ACTIVE) {
            throw new RuntimeException("进行中的活动无法删除");
        }
        
        eventRepository.deleteById(id);
    }
    
    @Transactional
    public Event publishEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        event.setStatus(Event.EventStatus.ACTIVE);
        return eventRepository.save(event);
    }
    
    @Transactional
    public Event cancelEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        event.setStatus(Event.EventStatus.CANCELLED);
        return eventRepository.save(event);
    }
    
    public Map<String, Object> getEventStats(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", registrationRepository.countByEventId(id));
        stats.put("approved", registrationRepository.countByEventIdAndStatus(id, Registration.RegistrationStatus.APPROVED));
        stats.put("pending", registrationRepository.countByEventIdAndStatus(id, Registration.RegistrationStatus.PENDING));
        stats.put("checkedIn", registrationRepository.countByEventIdAndStatus(id, Registration.RegistrationStatus.CHECKED_IN));
        
        return stats;
    }
    
    public List<Event> getRecentEvents() {
        return eventRepository.findTop5ByOrderByCreateTimeDesc();
    }
    
    public long getTotalEventCount() {
        return eventRepository.count();
    }
    
    public long getActiveEventCount() {
        return eventRepository.countByStatus(Event.EventStatus.ACTIVE);
    }
}
