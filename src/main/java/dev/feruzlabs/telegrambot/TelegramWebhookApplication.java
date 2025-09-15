package dev.feruzlabs.telegrambot;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
public class TelegramWebhookApplication {

    public static void main(String[] args) {
        System.out.println("🚀 Telegram Webhook Bot ishga tushmoqda...");
        SpringApplication.run(TelegramWebhookApplication.class, args);
        System.out.println("✅ Bot muvaffaqiyatli ishga tushdi!");
    }
}
