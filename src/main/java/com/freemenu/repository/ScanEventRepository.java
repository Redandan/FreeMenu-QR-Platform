package com.freemenu.repository;

import com.freemenu.entity.ScanEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScanEventRepository extends JpaRepository<ScanEvent, Long> {
    List<ScanEvent> findByRestaurantId(Long restaurantId);
    
    @Query("SELECT COUNT(s) FROM ScanEvent s WHERE s.restaurant.id = ?1 AND s.scannedAt >= ?2")
    Long countByRestaurantIdAndScannedAtAfter(Long restaurantId, LocalDateTime startTime);
}
