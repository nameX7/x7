package com.example.bot.controller;

import com.example.bot.telegram.TrailingStopTelegramHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class TrailingStopController {

    @Autowired
    private TrailingStopTelegramHandler trailingStopHandler;

    /**
     * Handles trailing stop related commands and messages
     */
    public BotApiMethod<?> processTrailingStopUpdate(Long userId, Update update) {
        // Handle callback queries (button presses)
        if (update.hasCallbackQuery()) {
            String callbackData = update.getCallbackQuery().getData();
            return trailingStopHandler.handleTrailingStopCallback(userId, callbackData);
        }
        
        // Handle text messages for multi-step configuration
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            return trailingStopHandler.handleTrailingStopMessage(userId, messageText);
        }
        
        return null;
    }
    
    /**
     * Handles the initial trailing stop command
     */
    public BotApiMethod<?> handleTrailingStopCommand(Long userId) {
        return trailingStopHandler.handleTrailingStopCommand(userId);
    }
}