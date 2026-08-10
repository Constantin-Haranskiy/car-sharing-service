package com.car.service.core.service.impl;

import com.car.service.core.exception.SendNotificationException;
import com.car.service.core.service.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Service
public class TelegramNotificationService implements NotificationService {
    private final TelegramClient telegramClient;

    @Value("${telegram.chat.id}")
    private String chatId;

    TelegramNotificationService(@Value("${telegram.bot.token}") String botToken) {
        this.telegramClient = new OkHttpTelegramClient(botToken);
    }

    @Override
    public void sendNotification(String message) {
        try {
            SendMessage sendMessage = new SendMessage(chatId, message);
            sendMessage.enableHtml(true);
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            throw new SendNotificationException(
                    "Exception occurred while sending message. " + e.getMessage());
        }
    }
}
