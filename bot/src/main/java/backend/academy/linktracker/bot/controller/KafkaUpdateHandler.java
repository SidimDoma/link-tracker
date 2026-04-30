package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "use-queue", havingValue = "true")
public class KafkaUpdateHandler implements UpdateHandler {

    private final TelegramBot bot;
    private final UpdateFormatter updateFormatter;

    @Override
    @KafkaListener(topics = "${app.kafka.topic-name}", groupId = "${app.kafka.consumer-group-id}")
    public void handleUpdate(LinkUpdate update) {
        log.info("Kafka Update received: {}", update);
        processUpdate(update);
    }

    private void processUpdate(LinkUpdate update) {
        System.out.println("Target chatId: " + update.chatId());
        System.out.println("Update ID: " + update.id());

        if (update.chatId() == null) {
            log.warn("Received Kafka update with null chatId");
            return;
        }

        String message = updateFormatter.formatMessage(update);
        SendMessage sendMessage = new SendMessage(update.chatId(), message);

        log.info("Sending message to {}: {}", update.chatId(), message);

        try {
            bot.execute(sendMessage.parseMode(ParseMode.HTML));
            log.info("Successfully sent notification to chat {}", update.chatId());
        } catch (Exception e) {
            log.error("Failed to send to chatId {}: {}", update.chatId(), e.getMessage());
        }
    }
}
