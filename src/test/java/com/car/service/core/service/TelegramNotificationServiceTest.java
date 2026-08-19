package com.car.service.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.car.service.core.exception.SendNotificationException;
import com.car.service.core.service.impl.TelegramNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@ExtendWith(MockitoExtension.class)
class TelegramNotificationServiceTest {
    private static final String SEND_NOTIFICATION_MESSAGE_EXCEPTION =
            "Exception occurred while sending message. ";

    @Mock
    private TelegramClient telegramClient;

    @InjectMocks
    private TelegramNotificationService notificationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(notificationService, "chatId", "chatId");
    }

    @Test
    @DisplayName("Verify sendNotification() method works")
    void sendNotification_WithValidMessage_SendsMessageViaTelegramClient()
            throws TelegramApiException {
        when(telegramClient.execute(any(SendMessage.class))).thenReturn(null);

        notificationService.sendNotification("test message");

        verify(telegramClient, times(1)).execute(any(SendMessage.class));
        verifyNoMoreInteractions(telegramClient);
    }

    @Test
    @DisplayName("Verify sendNotification() method throws error")
    void sendNotification_WithNotValidParams_ThrowsSendNotificationException()
            throws TelegramApiException {
        when(telegramClient.execute(any(SendMessage.class))).thenThrow(new TelegramApiException(""));

        // WHEN
        Exception exception = assertThrows(SendNotificationException.class,
                () -> notificationService.sendNotification("test message"));
        String actualMessage = exception.getMessage();

        // THEN
        assertEquals(SEND_NOTIFICATION_MESSAGE_EXCEPTION, actualMessage);
        verify(telegramClient, times(1)).execute(any(SendMessage.class));
        verifyNoMoreInteractions(telegramClient);
    }
}