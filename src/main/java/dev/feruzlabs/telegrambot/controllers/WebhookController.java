package dev.feruzlabs.telegrambot.controllers;

import dev.feruzlabs.telegrambot.InteractiveWebhookBot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.logging.Logger;

@RestController
public class WebhookController {

    private static final Logger logger = Logger.getLogger(WebhookController.class.getName());

    @Autowired
    private InteractiveWebhookBot telegramBot;

    @PostMapping("${telegram.webhook.path}")
    public ResponseEntity<BotApiMethod<?>> onUpdateReceived(@RequestBody Update update) {
        try {
            logger.info("📩 Yangi update qabul qilindi: " + update.getUpdateId());

            BotApiMethod<?> response = telegramBot.onWebhookUpdateReceived(update);

            if (response != null) {
                logger.info("📤 Javob yuborildi");
                return ResponseEntity.ok(response);
            } else {
                logger.info("📭 Javob yo'q");
                return ResponseEntity.ok().build();
            }

        } catch (Exception e) {
            logger.severe("❌ Update qayta ishlashda xato: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/")
    public ResponseEntity<String> index() {
        return ResponseEntity.ok("""
            <!DOCTYPE html>
            <html>
            <head>
                <title>Telegram Bot</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 50px; background: #f5f5f5; }
                    .container { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
                    .status { color: #28a745; font-size: 24px; margin-bottom: 20px; }
                    .info { background: #e9ecef; padding: 15px; border-radius: 5px; margin: 10px 0; }
                </style>
            </head>
            <body>
                <div class="container">
                    <h1>🤖 Telegram Webhook Bot</h1>
                    <div class="status">✅ Bot ishlayapti!</div>
                    
                    <div class="info">
                        <h3>📋 Ma'lumotlar:</h3>
                        <p><strong>Status:</strong> Faol</p>
                        <p><strong>Type:</strong> Webhook Bot</p>
                        <p><strong>Framework:</strong> Spring Boot</p>
                        <p><strong>API Version:</strong> TelegramBots 6.8.0</p>
                    </div>
                    
                    <div class="info">
                        <h3>🔧 Imkoniyatlar:</h3>
                        <ul>
                            <li>Interactive Keyboard</li>
                            <li>Poll va Quiz</li>
                            <li>Kontakt va Joylashuv</li>
                            <li>Baholash tizimi</li>
                            <li>Forma to'ldirish</li>
                            <li>Real-time javob</li>
                        </ul>
                    </div>
                    
                    <div class="info">
                        <h3>📞 Ishlatish:</h3>
                        <p>Botni Telegram da toping va <code>/start</code> buyrug'ini yuboring!</p>
                    </div>
                </div>
            </body>
            </html>
        """);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("✅ Bot sog'lom va ishlayapti!");
    }

    @GetMapping("/status")
    public ResponseEntity<Object> status() {
        return ResponseEntity.ok(new Object() {
            public final String status = "running";
            public final String type = "webhook";
            public final String framework = "Spring Boot";
            public final String botUsername = telegramBot.getBotUsername();
            public final long timestamp = System.currentTimeMillis();
        });
    }
}