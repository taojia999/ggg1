package com.university.event.repository;

import com.university.event.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    Page<Event> findByStatus(Event.EventStatus status, Pageable pageable);
    
    Page<Event> findByCollege(String college, Pageable pageable);
    
    Page<Event> findByType(String type, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(:type IS NULL OR e.type = :type) AND " +
           "(:college IS NULL OR e.college = :college) AND " +
           "(:keyword IS NULL OR e.name LIKE CONCAT('%', :keyword, '%'))")
    Page<Event> searchEvents(@Param("status") Event.EventStatus status,
                            @Param("type") String type,
                            @Param("college") String college,
                            @Param("keyword") String keyword,
                            Pageable pageable);
    
    @Query("SELECT COUNT(e) FROM Event e WHERE e.status = :status")
    long countByStatus(@Param("status") Event.EventStatus status);
    
    List<Event> findTop5ByOrderByCreateTimeDesc();
    
    List<Event> findTop2ByOrderByCurrentRegistrationsDesc();
    
    List<Event> findByStatusOrderByCurrentRegistrationsDesc(Event.EventStatus status, Pageable pageable);
}
