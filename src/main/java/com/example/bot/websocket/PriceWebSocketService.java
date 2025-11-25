package com.example.bot.websocket;

import com.example.bot.service.TrailingStopService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.net.http.WebSocket.Listener;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PriceWebSocketService implements Listener {

    @Autowired
    private TrailingStopService trailingStopService;

    private WebSocket webSocket;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ConcurrentHashMap<String, Boolean> subscribedSymbols = new ConcurrentHashMap<>();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @PostConstruct
    public void init() {
        connectToPriceFeed();
    }

    @PreDestroy
    public void close() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Shutting down");
        }
    }

    public void connectToPriceFeed() {
        try {
            webSocket = httpClient.newWebSocketBuilder()
                    .buildAsync(URI.create("wss://stream.binance.com:9443/ws/!ticker@arr"), this)
                    .join();
        } catch (Exception e) {
            System.err.println("Failed to connect to price feed: " + e.getMessage());
        }
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        System.out.println("Connected to price feed WebSocket");
        webSocket.request(1);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        try {
            JsonNode messages = objectMapper.readTree(data.toString());
            for (JsonNode message : messages) {
                String symbol = message.get("s").asText();
                String priceStr = message.get("c").asText(); // Current price
                BigDecimal price = new BigDecimal(priceStr);
                
                // Update trailing stop service with new price
                trailingStopService.updateCurrentPrice(symbol, price);
            }
        } catch (IOException e) {
            System.err.println("Error processing WebSocket message: " + e.getMessage());
        }
        
        webSocket.request(1);
        return null;
    }

    @Override
    public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
        return null;
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        System.err.println("WebSocket error: " + error.getMessage());
        // Attempt to reconnect
        try {
            Thread.sleep(5000);
            connectToPriceFeed();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        System.out.println("WebSocket closed: " + reason);
        // Attempt to reconnect
        try {
            Thread.sleep(5000);
            connectToPriceFeed();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return null;
    }
}