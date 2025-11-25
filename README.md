# Trailing Stop Module for Crypto Trading Bot

This module implements a trailing stop feature for a Java-based crypto trading bot with Telegram interface.

## Features

- **User Configuration via Telegram**:
  - Set activation percentage (distance from entry point)
  - Set range percentage (rollback size for closing)
  - Select take profits (TP1-TP5) to keep

- **Telegram Interface**:
  - "Trailing" button in main menu
  - Submenu with "Configure" and "Modify" options
  - Step-by-step number input
  - Take profit selection with checkbox-style buttons

- **Logic**:
  - Trailing stop activates when price reaches activation percentage
  - After activation, tracks price peak
  - Closes 100% position when price rolls back by range percentage
  - Selected take profits are set before activation

- **Compatibility**:
  - Does not conflict with "stop in profit" (that takes priority)
  - Works with partial closes (remainder goes to trailing)

## Components

### 1. Entity: TrailingStopSettings
- Stores configuration in database
- Tracks entry price, highest price, activation status

### 2. Service: TrailingStopService
- Main business logic
- Scheduled checks every 2 seconds
- Price monitoring and position closing

### 3. WebSocket: PriceWebSocketService
- Real-time price updates from exchange
- Updates current prices for monitoring

### 4. Telegram Handler: TrailingStopTelegramHandler
- Handles user interactions
- Multi-step configuration flow
- Button-based take profit selection

## Usage

1. User sends `/trailing` command to bot
2. Bot presents menu with "Configure" and "Modify" options
3. User selects "Configure"
4. Bot asks for:
   - Activation percentage (e.g., 0.5%)
   - Range percentage (e.g., 0.3%)
   - Trading symbol (e.g., BTCUSDT)
   - Entry price
5. User selects take profits (TP1-TP5) using buttons
6. Settings are saved and monitoring begins

## Architecture

- JPA Entity for data persistence
- Scheduled service checking every 2 seconds
- WebSocket for real-time price updates
- Telegram bot integration for user interaction
- Proper state management for multi-step configuration

## Integration

To integrate with your existing bot:
1. Add the entities, repositories, services, and handlers to your project
2. Ensure your main bot class can handle the new commands
3. Configure WebSocket connection for your exchange
4. Add the scheduling configuration to your main application class