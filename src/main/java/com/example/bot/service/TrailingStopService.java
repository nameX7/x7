package com.example.bot.service;

import com.example.bot.entity.TrailingStopSettings;
import com.example.bot.repository.TrailingStopSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TrailingStopService {

    @Autowired
    private TrailingStopSettingsRepository repository;

    // Map to store current prices for symbols (would be updated via WebSocket)
    private final Map<String, BigDecimal> currentPrices = new ConcurrentHashMap<>();

    /**
     * Updates the current price for a symbol (called by WebSocket listener)
     */
    public void updateCurrentPrice(String symbol, BigDecimal price) {
        currentPrices.put(symbol, price);
    }

    /**
     * Sets up trailing stop for a symbol
     */
    public TrailingStopSettings setupTrailingStop(Long userId, String symbol, 
                                                 BigDecimal activationPercent, 
                                                 BigDecimal rangePercent,
                                                 Boolean tp1Active, Boolean tp2Active, 
                                                 Boolean tp3Active, Boolean tp4Active, 
                                                 Boolean tp5Active,
                                                 BigDecimal entryPrice) {
        
        TrailingStopSettings settings = repository.findByUserIdAndSymbol(userId, symbol)
                .orElse(new TrailingStopSettings(userId, symbol));
        
        settings.setActivationPercent(activationPercent);
        settings.setRangePercent(rangePercent);
        settings.setTp1Active(tp1Active != null ? tp1Active : false);
        settings.setTp2Active(tp2Active != null ? tp2Active : false);
        settings.setTp3Active(tp3Active != null ? tp3Active : false);
        settings.setTp4Active(tp4Active != null ? tp4Active : false);
        settings.setTp5Active(tp5Active != null ? tp5Active : false);
        settings.setEntryPrice(entryPrice);
        settings.setHighestPrice(entryPrice); // Initially set highest price to entry price
        settings.setIsActive(true);
        settings.setIsTriggered(false);
        
        return repository.save(settings);
    }

    /**
     * Cancels trailing stop for a symbol
     */
    public boolean cancelTrailingStop(Long userId, String symbol) {
        return repository.findByUserIdAndSymbol(userId, symbol)
                .map(settings -> {
                    settings.setIsActive(false);
                    repository.save(settings);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Scheduled task to check trailing stops every 2 seconds
     */
    @Scheduled(fixedDelay = 2000)
    public void checkTrailingStops() {
        List<TrailingStopSettings> activeSettings = repository.findAllActiveNotTriggered();
        
        for (TrailingStopSettings settings : activeSettings) {
            checkTrailingStop(settings);
        }
    }

    /**
     * Checks if a specific trailing stop should be triggered
     */
    private void checkTrailingStop(TrailingStopSettings settings) {
        String symbol = settings.getSymbol();
        BigDecimal currentPrice = currentPrices.get(symbol);
        
        if (currentPrice == null) {
            return; // No current price available
        }

        // Calculate activation price (price needed to activate trailing stop)
        BigDecimal activationPrice = calculateActivationPrice(
            settings.getEntryPrice(), 
            settings.getActivationPercent(), 
            symbol
        );

        // Check if trailing stop is activated (price has reached activation level)
        boolean isActivated = isPriceReachedActivationLevel(currentPrice, activationPrice, symbol);

        if (!isActivated) {
            // Trailing stop not yet activated, continue monitoring
            return;
        }

        // Update highest price if current price is higher
        if (isPriceHigher(currentPrice, settings.getHighestPrice(), symbol)) {
            settings.setHighestPrice(currentPrice);
            repository.save(settings);
        }

        // Calculate trailing stop price (highest price minus range percentage)
        BigDecimal trailingStopPrice = calculateTrailingStopPrice(
            settings.getHighestPrice(), 
            settings.getRangePercent(), 
            symbol
        );

        // Check if price has dropped below trailing stop level
        if (isPriceBelowTrailingStop(currentPrice, trailingStopPrice, symbol)) {
            // Trigger trailing stop - close position
            triggerTrailingStop(settings);
        }
    }

    /**
     * Calculate the price at which trailing stop gets activated
     */
    private BigDecimal calculateActivationPrice(BigDecimal entryPrice, BigDecimal activationPercent, String symbol) {
        // For long positions: entryPrice * (1 + activationPercent/100)
        // For short positions: entryPrice * (1 - activationPercent/100)
        // This implementation assumes long positions - adjust as needed for short positions
        BigDecimal multiplier = BigDecimal.ONE.add(activationPercent.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP));
        return entryPrice.multiply(multiplier).setScale(8, RoundingMode.HALF_UP);
    }

    /**
     * Calculate the trailing stop price (highest price minus range percentage)
     */
    private BigDecimal calculateTrailingStopPrice(BigDecimal highestPrice, BigDecimal rangePercent, String symbol) {
        // For long positions: highestPrice * (1 - rangePercent/100)
        // For short positions: highestPrice * (1 + rangePercent/100)
        // This implementation assumes long positions - adjust as needed for short positions
        BigDecimal multiplier = BigDecimal.ONE.subtract(rangePercent.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP));
        return highestPrice.multiply(multiplier).setScale(8, RoundingMode.HALF_UP);
    }

    /**
     * Check if current price has reached activation level
     */
    private boolean isPriceReachedActivationLevel(BigDecimal currentPrice, BigDecimal activationPrice, String symbol) {
        // For long positions: currentPrice >= activationPrice
        // For short positions: currentPrice <= activationPrice
        // This implementation assumes long positions - adjust as needed for short positions
        return currentPrice.compareTo(activationPrice) >= 0;
    }

    /**
     * Check if current price is higher than previous highest price
     */
    private boolean isPriceHigher(BigDecimal currentPrice, BigDecimal highestPrice, String symbol) {
        return currentPrice.compareTo(highestPrice) > 0;
    }

    /**
     * Check if current price is below trailing stop level
     */
    private boolean isPriceBelowTrailingStop(BigDecimal currentPrice, BigDecimal trailingStopPrice, String symbol) {
        // For long positions: currentPrice <= trailingStopPrice
        // For short positions: currentPrice >= trailingStopPrice
        // This implementation assumes long positions - adjust as needed for short positions
        return currentPrice.compareTo(trailingStopPrice) <= 0;
    }

    /**
     * Trigger the trailing stop - close position and update settings
     */
    private void triggerTrailingStop(TrailingStopSettings settings) {
        // In a real implementation, this would call the exchange API to close the position
        // For now, we'll just update the settings to indicate it's triggered
        
        settings.setIsTriggered(true);
        settings.setIsActive(false);
        repository.save(settings);
        
        // Here you would implement the actual position closing logic
        System.out.println("Trailing stop triggered for symbol: " + settings.getSymbol() + 
                          " at price: " + currentPrices.get(settings.getSymbol()));
    }

    /**
     * Gets active trailing stop settings for a user and symbol
     */
    public TrailingStopSettings getActiveTrailingStop(Long userId, String symbol) {
        return repository.findByUserIdAndSymbol(userId, symbol)
                .filter(settings -> settings.getIsActive())
                .orElse(null);
    }
}