package com.example.bot.telegram;

import com.example.bot.entity.TrailingStopSettings;
import com.example.bot.service.TrailingStopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TrailingStopTelegramHandler {

    @Autowired
    private TrailingStopService trailingStopService;

    // Map to store user states for multi-step configuration
    private final Map<Long, UserTrailingStopState> userStates = new ConcurrentHashMap<>();

    public enum TrailingStopStep {
        AWAITING_ACTIVATION_PERCENT,
        AWAITING_RANGE_PERCENT,
        SELECTING_TAKE_PROFILES,
        AWAITING_SYMBOL,
        AWAITING_ENTRY_PRICE
    }

    public static class UserTrailingStopState {
        public TrailingStopStep currentStep;
        public BigDecimal activationPercent;
        public BigDecimal rangePercent;
        public Boolean tp1Active = false;
        public Boolean tp2Active = false;
        public Boolean tp3Active = false;
        public Boolean tp4Active = false;
        public Boolean tp5Active = false;
        public String symbol;
        public BigDecimal entryPrice;
    }

    public BotApiMethod<?> handleTrailingStopCommand(Long userId) {
        // Create main trailing stop menu
        SendMessage message = new SendMessage();
        message.setChatId(userId.toString());
        message.setText("Выберите действие для трейлинг-стопа:");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        // Add buttons for "Настроить" and "Изменить"
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        InlineKeyboardButton configureButton = new InlineKeyboardButton();
        configureButton.setText("Настроить");
        configureButton.setCallbackData("trailing_configure");
        row1.add(configureButton);

        InlineKeyboardButton modifyButton = new InlineKeyboardButton();
        modifyButton.setText("Изменить");
        modifyButton.setCallbackData("trailing_modify");
        row1.add(modifyButton);

        keyboard.add(row1);
        markup.setKeyboard(keyboard);
        message.setReplyMarkup(markup);

        return message;
    }

    public BotApiMethod<?> handleTrailingStopCallback(Long userId, String callbackData) {
        switch (callbackData) {
            case "trailing_configure":
                return startConfiguration(userId);
            case "trailing_modify":
                return startModification(userId);
            case "tp1_toggle":
                return toggleTakeProfile(userId, 1);
            case "tp2_toggle":
                return toggleTakeProfile(userId, 2);
            case "tp3_toggle":
                return toggleTakeProfile(userId, 3);
            case "tp4_toggle":
                return toggleTakeProfile(userId, 4);
            case "tp5_toggle":
                return toggleTakeProfile(userId, 5);
            case "confirm_settings":
                return confirmSettings(userId);
            case "cancel_settings":
                return cancelConfiguration(userId);
            default:
                return SendMessage.builder()
                        .chatId(userId.toString())
                        .text("Неизвестная команда.")
                        .build();
        }
    }

    public BotApiMethod<?> handleTrailingStopMessage(Long userId, String messageText) {
        UserTrailingStopState state = userStates.computeIfAbsent(userId, k -> new UserTrailingStopState());

        try {
            switch (state.currentStep) {
                case AWAITING_ACTIVATION_PERCENT:
                    state.activationPercent = new BigDecimal(messageText.replace(",", "."));
                    state.currentStep = TrailingStopStep.AWAITING_RANGE_PERCENT;
                    return requestRangePercent(userId);
                
                case AWAITING_RANGE_PERCENT:
                    state.rangePercent = new BigDecimal(messageText.replace(",", "."));
                    state.currentStep = TrailingStopStep.AWAITING_SYMBOL;
                    return requestSymbol(userId);
                
                case AWAITING_SYMBOL:
                    state.symbol = messageText.toUpperCase();
                    state.currentStep = TrailingStopStep.AWAITING_ENTRY_PRICE;
                    return requestEntryPrice(userId);
                    
                case AWAITING_ENTRY_PRICE:
                    state.entryPrice = new BigDecimal(messageText.replace(",", "."));
                    state.currentStep = TrailingStopStep.SELECTING_TAKE_PROFILES;
                    return showTakeProfitSelection(userId);
                
                default:
                    return SendMessage.builder()
                            .chatId(userId.toString())
                            .text("Пожалуйста, используйте кнопки меню для навигации.")
                            .build();
            }
        } catch (NumberFormatException e) {
            return SendMessage.builder()
                    .chatId(userId.toString())
                    .text("Пожалуйста, введите корректное числовое значение.")
                    .build();
        }
    }

    private BotApiMethod<?> startConfiguration(Long userId) {
        UserTrailingStopState state = userStates.computeIfAbsent(userId, k -> new UserTrailingStopState());
        state.currentStep = TrailingStopStep.AWAITING_ACTIVATION_PERCENT;
        
        return SendMessage.builder()
                .chatId(userId.toString())
                .text("Введите процент активации трейлинг-стопа (например, 0.5 для 0.5%):")
                .build();
    }

    private BotApiMethod<?> startModification(Long userId) {
        // First check if user has existing settings
        // In a real implementation, you would load existing settings from DB
        // For now, we'll start a new configuration
        return startConfiguration(userId);
    }

    private BotApiMethod<?> requestRangePercent(Long userId) {
        return SendMessage.builder()
                .chatId(userId.toString())
                .text("Введите диапазон изменения (размер отката для закрытия) в процентах (например, 0.3 для 0.3%):")
                .build();
    }

    private BotApiMethod<?> requestSymbol(Long userId) {
        return SendMessage.builder()
                .chatId(userId.toString())
                .text("Введите символ пары (например, BTCUSDT):")
                .build();
    }

    private BotApiMethod<?> requestEntryPrice(Long userId) {
        return SendMessage.builder()
                .chatId(userId.toString())
                .text("Введите цену входа:")
                .build();
    }

    private BotApiMethod<?> showTakeProfitSelection(Long userId) {
        SendMessage message = new SendMessage();
        message.setChatId(userId.toString());
        message.setText("Выберите тейк-профиты, которые нужно оставить (нажмите для переключения):");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();
        
        UserTrailingStopState state = userStates.get(userId);
        
        // Row 1: TP1 and TP2
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        InlineKeyboardButton tp1Button = new InlineKeyboardButton();
        tp1Button.setText("TP1 " + (state.tp1Active ? "✅" : "❌"));
        tp1Button.setCallbackData("tp1_toggle");
        row1.add(tp1Button);
        
        InlineKeyboardButton tp2Button = new InlineKeyboardButton();
        tp2Button.setText("TP2 " + (state.tp2Active ? "✅" : "❌"));
        tp2Button.setCallbackData("tp2_toggle");
        row1.add(tp2Button);
        
        keyboard.add(row1);
        
        // Row 2: TP3 and TP4
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        InlineKeyboardButton tp3Button = new InlineKeyboardButton();
        tp3Button.setText("TP3 " + (state.tp3Active ? "✅" : "❌"));
        tp3Button.setCallbackData("tp3_toggle");
        row2.add(tp3Button);
        
        InlineKeyboardButton tp4Button = new InlineKeyboardButton();
        tp4Button.setText("TP4 " + (state.tp4Active ? "✅" : "❌"));
        tp4Button.setCallbackData("tp4_toggle");
        row2.add(tp4Button);
        
        keyboard.add(row2);
        
        // Row 3: TP5
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        InlineKeyboardButton tp5Button = new InlineKeyboardButton();
        tp5Button.setText("TP5 " + (state.tp5Active ? "✅" : "❌"));
        tp5Button.setCallbackData("tp5_toggle");
        row3.add(tp5Button);
        
        keyboard.add(row3);
        
        // Row 4: Confirm and Cancel
        List<InlineKeyboardButton> row4 = new ArrayList<>();
        InlineKeyboardButton confirmButton = new InlineKeyboardButton();
        confirmButton.setText("Подтвердить");
        confirmButton.setCallbackData("confirm_settings");
        row4.add(confirmButton);
        
        InlineKeyboardButton cancelButton = new InlineKeyboardButton();
        cancelButton.setText("Отмена");
        cancelButton.setCallbackData("cancel_settings");
        row4.add(cancelButton);
        
        keyboard.add(row4);
        
        markup.setKeyboard(keyboard);
        message.setReplyMarkup(markup);
        
        return message;
    }

    private BotApiMethod<?> toggleTakeProfile(Long userId, int tpNumber) {
        UserTrailingStopState state = userStates.get(userId);
        if (state == null) {
            return SendMessage.builder()
                    .chatId(userId.toString())
                    .text("Ошибка: состояние не найдено.")
                    .build();
        }

        // Toggle the specific take profit
        switch (tpNumber) {
            case 1:
                state.tp1Active = !state.tp1Active;
                break;
            case 2:
                state.tp2Active = !state.tp2Active;
                break;
            case 3:
                state.tp3Active = !state.tp3Active;
                break;
            case 4:
                state.tp4Active = !state.tp4Active;
                break;
            case 5:
                state.tp5Active = !state.tp5Active;
                break;
        }

        // Resend the take profit selection with updated state
        return showTakeProfitSelection(userId);
    }

    private BotApiMethod<?> confirmSettings(Long userId) {
        UserTrailingStopState state = userStates.get(userId);
        if (state == null || state.currentStep != TrailingStopStep.SELECTING_TAKE_PROFILES) {
            return SendMessage.builder()
                    .chatId(userId.toString())
                    .text("Ошибка: неверный этап конфигурации.")
                    .build();
        }

        // Save the trailing stop settings
        TrailingStopSettings settings = trailingStopService.setupTrailingStop(
                userId,
                state.symbol,
                state.activationPercent,
                state.rangePercent,
                state.tp1Active,
                state.tp2Active,
                state.tp3Active,
                state.tp4Active,
                state.tp5Active,
                state.entryPrice
        );

        // Clear user state
        userStates.remove(userId);

        return SendMessage.builder()
                .chatId(userId.toString())
                .text(String.format(
                    "Трейлинг-стоп успешно настроен!\n" +
                    "Пара: %s\n" +
                    "Процент активации: %s%%\n" +
                    "Диапазон изменения: %s%%\n" +
                    "Тейк-профиты: TP1: %s, TP2: %s, TP3: %s, TP4: %s, TP5: %s\n" +
                    "Цена входа: %s",
                    settings.getSymbol(),
                    settings.getActivationPercent(),
                    settings.getRangePercent(),
                    settings.getTp1Active() ? "Да" : "Нет",
                    settings.getTp2Active() ? "Да" : "Нет",
                    settings.getTp3Active() ? "Да" : "Нет",
                    settings.getTp4Active() ? "Да" : "Нет",
                    settings.getTp5Active() ? "Да" : "Нет",
                    settings.getEntryPrice()
                ))
                .build();
    }

    private BotApiMethod<?> cancelConfiguration(Long userId) {
        userStates.remove(userId);
        
        return SendMessage.builder()
                .chatId(userId.toString())
                .text("Настройка трейлинг-стопа отменена.")
                .build();
    }
}