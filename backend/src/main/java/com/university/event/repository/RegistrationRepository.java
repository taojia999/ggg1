package com.university.event.repository;

import com.university.event.entity.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByEventId(Long eventId);
    
    Page<Registration> findByEventId(Long eventId, Pageable pageable);
    
    List<Registration> findByUserId(Long userId);
    
    Page<Registration> findByUserId(Long userId, Pageable pageable);
    
    Optional<Registration> findByUserIdAndEventId(Long userId, Long eventId);
    
    @Query("SELECT r FROM Registration r WHERE " +
           "(:eventId IS NULL OR r.event.id = :eventId) AND " +
           "(:status IS NULL OR r.status = :status)")
    Page<Registration> searchRegistrations(@Param("eventId") Long eventId,
                                          @Param("status") Registration.RegistrationStatus status,
                                          Pageable pageable);
    
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId")
    long countByEventId(@Param("eventId") Long eventId);
    
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId AND r.status = :status")
    long countByEventIdAndStatus(@Param("eventId") Long eventId, @Param("status") Registration.RegistrationStatus status);
    
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(r) FROM Registration r WHERE r.user.id = :userId AND r.status = :status")
    long countByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Registration.RegistrationStatus status);
    
    @Query("SELECT COALESCE(SUM(e.credit), 0) FROM Registration r JOIN r.event e WHERE r.user.id = :userId AND r.status = :status")
    Integer sumCreditsByUserId(@Param("userId") Long userId, @Param("status") Registration.RegistrationStatus status);
    
    @Query("SELECT r FROM Registration r WHERE r.user.id = :userId AND (:status IS NULL OR r.status = :status)")
    Page<Registration> searchByUserIdAndStatus(@Param("userId") Long userId, 
                                               @Param("status") Registration.RegistrationStatus status, 
                                               Pageable pageable);
    
    List<Registration> findByUserIdAndStatusIn(Long userId, List<Registration.RegistrationStatus> statuses);
    
    List<Registration> findByUserIdAndStatus(Long userId, Registration.RegistrationStatus status);
}
