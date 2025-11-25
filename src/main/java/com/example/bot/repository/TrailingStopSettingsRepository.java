package com.example.bot.repository;

import com.example.bot.entity.TrailingStopSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrailingStopSettingsRepository extends JpaRepository<TrailingStopSettings, Long> {
    
    Optional<TrailingStopSettings> findByUserIdAndSymbol(Long userId, String symbol);
    
    List<TrailingStopSettings> findAllByIsActiveTrue();
    
    @Query("SELECT t FROM TrailingStopSettings t WHERE t.isActive = true AND t.isTriggered = false")
    List<TrailingStopSettings> findAllActiveNotTriggered();
}