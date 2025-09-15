package dev.feruzlabs.telegrambot.config;

import dev.feruzlabs.telegrambot.InteractiveWebhookBot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.updates.SetWebhook;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.LongPollingBot;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import jakarta.annotation.PostConstruct;
import java.util.logging.Logger;

@Configuration
public class TelegramBotConfig {

    private static final Logger logger = Logger.getLogger(TelegramBotConfig.class.getName());

    @Value("${telegram.webhook.url}")
    private String webhookUrl;

    @Value("${telegram.webhook.path}")
    private String webhookPath;

    @Autowired
    private InteractiveWebhookBot telegramBot;

    @Bean
    public TelegramBotsApi telegramBotsApi() throws TelegramApiException {
        return new TelegramBotsApi(DefaultBotSession.class);
    }

    @PostConstruct
    public void init() {
        try {
            TelegramBotsApi botsApi = telegramBotsApi();
            botsApi.registerBot((LongPollingBot) telegramBot);

            // Webhook ni o'rnatish
            SetWebhook setWebhook = SetWebhook.builder()
                    .url(webhookUrl + webhookPath)
                    .build();

            telegramBot.execute(setWebhook);

            logger.info("🚀 Telegram Webhook Bot muvaffaqiyatli ishga tushdi!");
            logger.info("📍 Webhook URL: " + webhookUrl + webhookPath);
            logger.info("🤖 Bot username: " + telegramBot.getBotUsername());

        } catch (TelegramApiException e) {
            logger.severe("Telegram Bot ishga tushishda xato: " + e.getMessage());
            e.printStackTrace();
        }
    }
}