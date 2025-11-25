package com.example.bot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "trailing_stop_settings")
public class TrailingStopSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "symbol", nullable = false)
    private String symbol;
    
    @Column(name = "activation_percent", precision = 10, scale = 4)
    private BigDecimal activationPercent;
    
    @Column(name = "range_percent", precision = 10, scale = 4)
    private BigDecimal rangePercent;
    
    @Column(name = "tp1_active")
    private Boolean tp1Active = false;
    
    @Column(name = "tp2_active")
    private Boolean tp2Active = false;
    
    @Column(name = "tp3_active")
    private Boolean tp3Active = false;
    
    @Column(name = "tp4_active")
    private Boolean tp4Active = false;
    
    @Column(name = "tp5_active")
    private Boolean tp5Active = false;
    
    @Column(name = "entry_price", precision = 20, scale = 8)
    private BigDecimal entryPrice;
    
    @Column(name = "highest_price", precision = 20, scale = 8)
    private BigDecimal highestPrice;
    
    @Column(name = "is_active")
    private Boolean isActive = false;
    
    @Column(name = "is_triggered")
    private Boolean isTriggered = false;
    
    // Constructors
    public TrailingStopSettings() {}
    
    public TrailingStopSettings(Long userId, String symbol) {
        this.userId = userId;
        this.symbol = symbol;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
    
    public BigDecimal getActivationPercent() {
        return activationPercent;
    }
    
    public void setActivationPercent(BigDecimal activationPercent) {
        this.activationPercent = activationPercent;
    }
    
    public BigDecimal getRangePercent() {
        return rangePercent;
    }
    
    public void setRangePercent(BigDecimal rangePercent) {
        this.rangePercent = rangePercent;
    }
    
    public Boolean getTp1Active() {
        return tp1Active;
    }
    
    public void setTp1Active(Boolean tp1Active) {
        this.tp1Active = tp1Active;
    }
    
    public Boolean getTp2Active() {
        return tp2Active;
    }
    
    public void setTp2Active(Boolean tp2Active) {
        this.tp2Active = tp2Active;
    }
    
    public Boolean getTp3Active() {
        return tp3Active;
    }
    
    public void setTp3Active(Boolean tp3Active) {
        this.tp3Active = tp3Active;
    }
    
    public Boolean getTp4Active() {
        return tp4Active;
    }
    
    public void setTp4Active(Boolean tp4Active) {
        this.tp4Active = tp4Active;
    }
    
    public Boolean getTp5Active() {
        return tp5Active;
    }
    
    public void setTp5Active(Boolean tp5Active) {
        this.tp5Active = tp5Active;
    }
    
    public BigDecimal getEntryPrice() {
        return entryPrice;
    }
    
    public void setEntryPrice(BigDecimal entryPrice) {
        this.entryPrice = entryPrice;
    }
    
    public BigDecimal getHighestPrice() {
        return highestPrice;
    }
    
    public void setHighestPrice(BigDecimal highestPrice) {
        this.highestPrice = highestPrice;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsTriggered() {
        return isTriggered;
    }
    
    public void setIsTriggered(Boolean isTriggered) {
        this.isTriggered = isTriggered;
    }
}