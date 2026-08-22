package com.car.service.core.service.impl;

import com.car.service.core.exception.ExceptionMessages;
import com.car.service.core.exception.SendNotificationException;
import com.car.service.core.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Service
@RequiredArgsConstructor
public class TelegramNotificationService implements NotificationService {
    private final TelegramClient telegramClient;

    @Value("${telegram.chat.id}")
    private String chatId;

    @Override
    public void sendNotification(String message) {
        try {
            SendMessage sendMessage = new SendMessage(chatId, message);
            sendMessage.enableHtml(true);
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            throw new SendNotificationException(
                    String.format(ExceptionMessages.NOTIFICATION_SEND_ERROR, e.getMessage()));
        }
    }
}
