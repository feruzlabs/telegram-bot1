package dev.feruzlabs.telegrambot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class TelegramBotApplication {

    public static void main(String[] args) {
        try {
            // Bot API ni ishga tushirish
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);

            // Botni ro'yxatdan o'tkazish
            InteractiveTelegramBot bot = new InteractiveTelegramBot();
            botsApi.registerBot(bot);

            System.out.println("🤖 Telegram Bot muvaffaqiyatli ishga tushdi!");
            System.out.println("Bot username: " + bot.getBotUsername());
            System.out.println("Bot to'xtatish uchun Ctrl+C bosing...");

            // Botni ishlayotgan holatda saqlash
            Thread.currentThread().join();

        } catch (TelegramApiException e) {
            System.err.println("Telegram API xatosi: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.out.println("Bot to'xtatildi.");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Kutilmagan xato: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
