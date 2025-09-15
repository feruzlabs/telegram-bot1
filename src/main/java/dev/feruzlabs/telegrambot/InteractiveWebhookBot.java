package dev.feruzlabs.telegrambot;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramWebhookBot;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.polls.SendPoll;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.polls.PollAnswer;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Component
public class InteractiveWebhookBot extends TelegramWebhookBot {

    private static final Logger logger = Logger.getLogger(InteractiveWebhookBot.class.getName());

    @Value("${telegram.bot.token}")
    private String BOT_TOKEN;

    @Value("${telegram.bot.username}")
    private String BOT_USERNAME;

    @Value("${telegram.webhook.path}")
    private String webhookPath;

    // Foydalanuvchi sessiyalari
    private final Map<Long, UserSession> userSessions = new ConcurrentHashMap<>();

    // Foydalanuvchi sessiyasi uchun class
    public static class UserSession {
        private String step = "";
        private Map<String, Object> data = new HashMap<>();
        private LocalDateTime lastTime = LocalDateTime.now();

        // Getters va Setters
        public String getStep() { return step; }
        public void setStep(String step) { this.step = step; }
        public Map<String, Object> getData() { return data; }
        public void setData(Map<String, Object> data) { this.data = data; }
        public LocalDateTime getLastTime() { return lastTime; }
        public void setLastTime(LocalDateTime lastTime) { this.lastTime = lastTime; }
    }

    @Override
    public BotApiMethod<?> onWebhookUpdateReceived(Update update) {
        try {
            if (update.hasMessage()) {
                return handleMessage(update.getMessage());
            } else if (update.hasCallbackQuery()) {
                return handleCallbackQuery(update.getCallbackQuery());
            } else if (update.hasPollAnswer()) {
                handlePollAnswer(update.getPollAnswer());
                return null;
            }
        } catch (Exception e) {
            logger.severe("Error processing update: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private BotApiMethod<?> handleMessage(Message message) {
        Long chatId = message.getChatId();
        String text = message.getText();

        if (text == null) return null;

        try {
            if (text.startsWith("/")) {
                return handleCommands(message);
            } else {
                return handleTextInput(message);
            }
        } catch (Exception e) {
            logger.severe("Error handling message: " + e.getMessage());
            return createErrorMessage(chatId, "Xato yuz berdi. Qaytadan urinib ko'ring.");
        }
    }

    private BotApiMethod<?> handleCommands(Message message) {
        Long chatId = message.getChatId();
        String command = message.getText().split(" ")[0].substring(1);

        switch (command) {
            case "start":
            case "menu":
                return createMainMenu(chatId);
            case "poll":
                return createPoll(chatId);
            case "quiz":
                return createQuiz(chatId);
            case "contact":
                return createContactRequest(chatId);
            case "location":
                return createLocationRequest(chatId);
            case "rating":
                return createRatingKeyboard(chatId);
            case "keyboard":
                return createReplyKeyboard(chatId);
            case "remove":
                return removeKeyboard(chatId);
            default:
                return createSimpleMessage(chatId, "Noma'lum buyruq. /menu bosing.");
        }
    }

    // Asosiy menyu yaratish
    private SendMessage createMainMenu(Long chatId) {
        String text = """
                🤖 *Asosiy Menyu*
                
                Quyidagi imkoniyatlarni sinab ko'ring:
                """;

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-qator
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("📊 So'rovnoma", "poll_menu"));
        row1.add(createInlineButton("🧠 Test", "quiz_menu"));
        rows.add(row1);

        // 2-qator
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("⭐ Baholash", "rating_menu"));
        row2.add(createInlineButton("📝 Forma", "form_menu"));
        rows.add(row2);

        // 3-qator
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("⌨️ Klaviatura", "keyboard_menu"));
        row3.add(createInlineButton("📞 Kontakt", "contact_menu"));
        rows.add(row3);

        // 4-qator
        List<InlineKeyboardButton> row4 = new ArrayList<>();
        row4.add(createInlineButton("🎮 O'yinlar", "games_menu"));
        row4.add(createInlineButton("ℹ️ Yordam", "help"));
        rows.add(row4);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setParseMode("Markdown");
        message.setReplyMarkup(keyboard);

        return message;
    }

    // Poll yaratish
    private SendPoll createPoll(Long chatId) {
        SendPoll poll = new SendPoll();
        poll.setChatId(chatId);
        poll.setQuestion("Sizning sevimli dasturlash tilingiz qaysi?");

        List<String> options = Arrays.asList(
                "Python", "JavaScript", "Java", "Go", "C++", "Boshqa"
        );
        poll.setOptions(options);
        poll.setIsAnonymous(false);

        return poll;
    }

    // Quiz yaratish
    private SendPoll createQuiz(Long chatId) {
        SendPoll quiz = new SendPoll();
        quiz.setChatId(chatId);
        quiz.setQuestion("Java tilida JVM nimani anglatadi?");

        List<String> options = Arrays.asList(
                "Java Virtual Machine",
                "Java Version Manager",
                "Java Variable Method",
                "Java Video Mode"
        );
        quiz.setOptions(options);
        quiz.setType("quiz");
        quiz.setCorrectOptionId(0);
        quiz.setExplanation("JVM - Java Virtual Machine, Java kodlarini ishga tushiruvchi virtual mashina.");
        quiz.setIsAnonymous(false);

        return quiz;
    }

    // Baholash klaviaturasi yaratish
    private SendMessage createRatingKeyboard(Long chatId) {
        String text = "Bizning xizmatimizni baholang:";

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-qator
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("⭐", "rate_1"));
        row1.add(createInlineButton("⭐⭐", "rate_2"));
        row1.add(createInlineButton("⭐⭐⭐", "rate_3"));
        rows.add(row1);

        // 2-qator
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("⭐⭐⭐⭐", "rate_4"));
        row2.add(createInlineButton("⭐⭐⭐⭐⭐", "rate_5"));
        rows.add(row2);

        // Orqaga tugmasi
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(createInlineButton("🔙 Orqaga", "back_main"));
        rows.add(row3);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    // Reply klaviatura yaratish
    private SendMessage createReplyKeyboard(Long chatId) {
        String text = "Reply klaviaturasi yoqildi. Tugmalarni bosing:";

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        List<KeyboardRow> rows = new ArrayList<>();

        // 1-qator - Kontakt va joylashuv
        KeyboardRow row1 = new KeyboardRow();
        KeyboardButton contactButton = new KeyboardButton("📞 Kontakt ulashish");
        contactButton.setRequestContact(true);
        KeyboardButton locationButton = new KeyboardButton("📍 Joylashuvni yuborish");
        locationButton.setRequestLocation(true);
        row1.add(contactButton);
        row1.add(locationButton);
        rows.add(row1);

        // 2-qator
        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("📊 Statistika"));
        row2.add(new KeyboardButton("⚙️ Sozlamalar"));
        rows.add(row2);

        // 3-qator
        KeyboardRow row3 = new KeyboardRow();
        row3.add(new KeyboardButton("🔙 Asosiy menyu"));
        row3.add(new KeyboardButton("❌ Klaviaturani yashirish"));
        rows.add(row3);

        keyboard.setKeyboard(rows);
        keyboard.setResizeKeyboard(true);
        keyboard.setOneTimeKeyboard(false);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    // Klaviaturani olib tashlash
    private SendMessage removeKeyboard(Long chatId) {
        String text = "Klaviatura yashirildi!";

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(new ReplyKeyboardRemove(true));

        return message;
    }

    // Kontakt so'rash
    private SendMessage createContactRequest(Long chatId) {
        String text = "Kontaktingizni ulashing:";

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardRow row = new KeyboardRow();
        KeyboardButton button = new KeyboardButton("📞 Telefon raqamni ulashish");
        button.setRequestContact(true);
        row.add(button);
        rows.add(row);

        keyboard.setKeyboard(rows);
        keyboard.setOneTimeKeyboard(true);
        keyboard.setResizeKeyboard(true);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    // Joylashuv so'rash
    private SendMessage createLocationRequest(Long chatId) {
        String text = "Joylashuvingizni ulashing:";

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardRow row = new KeyboardRow();
        KeyboardButton button = new KeyboardButton("📍 Joylashuvni yuborish");
        button.setRequestLocation(true);
        row.add(button);
        rows.add(row);

        keyboard.setKeyboard(rows);
        keyboard.setOneTimeKeyboard(true);
        keyboard.setResizeKeyboard(true);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    // Matn kiritishlarni qayta ishlash
    private BotApiMethod<?> handleTextInput(Message message) {
        Long chatId = message.getChatId();
        String text = message.getText();

        // Maxsus tugmalar
        switch (text) {
            case "📞 Kontakt ulashish":
                if (message.getContact() != null) {
                    String responseText = String.format(
                            "Rahmat! Sizning kontaktingiz qabul qilindi:\n📞 %s\n👤 %s %s",
                            message.getContact().getPhoneNumber(),
                            message.getContact().getFirstName(),
                            message.getContact().getLastName() != null ? message.getContact().getLastName() : ""
                    );
                    return createSimpleMessage(chatId, responseText);
                }
                break;
            case "📍 Joylashuvni yuborish":
                if (message.getLocation() != null) {
                    String responseText = String.format(
                            "Joylashuv qabul qilindi:\n🌍 Lat: %f, Lon: %f",
                            message.getLocation().getLatitude(),
                            message.getLocation().getLongitude()
                    );
                    return createSimpleMessage(chatId, responseText);
                }
                break;
            case "📊 Statistika":
                return createStatistics(chatId);
            case "⚙️ Sozlamalar":
                return createSettings(chatId);
            case "🔙 Asosiy menyu":
                return createMainMenu(chatId);
            case "❌ Klaviaturani yashirish":
                return removeKeyboard(chatId);
            default:
                // Foydalanuvchi sessiyasini tekshirish
                UserSession session = getUserSession(chatId);
                if (!session.getStep().isEmpty()) {
                    return handleFormStep(message, session);
                } else {
                    return createEchoMessage(message);
                }
        }
        return null;
    }

    // Callback query larni qayta ishlash
    private BotApiMethod<?> handleCallbackQuery(CallbackQuery callbackQuery) {
        Long chatId = callbackQuery.getMessage().getChatId();
        String data = callbackQuery.getData();

        // Callback javobini tayyorlash
        AnswerCallbackQuery answer = new AnswerCallbackQuery();
        answer.setCallbackQueryId(callbackQuery.getId());

        try {
            // Callback ni async yuborish
            executeAsync(answer);
        } catch (TelegramApiException e) {
            logger.warning("Error sending callback answer: " + e.getMessage());
        }

        switch (data) {
            case "poll_menu":
                return createPollMenu(chatId);
            case "quiz_menu":
                return createQuizMenu(chatId);
            case "rating_menu":
                return createRatingKeyboard(chatId);
            case "form_menu":
                return startForm(chatId);
            case "keyboard_menu":
                return createKeyboardMenu(chatId);
            case "contact_menu":
                return createContactMenu(chatId);
            case "games_menu":
                return createGamesMenu(chatId);
            case "back_main":
                return createMainMenu(chatId);
            case "help":
                return createHelp(chatId);
            case "create_poll":
                return createPoll(chatId);
            case "create_quiz":
                return createQuiz(chatId);
            case "reply_keyboard":
                return createReplyKeyboard(chatId);
            case "request_phone":
                return createContactRequest(chatId);
            case "request_location":
                return createLocationRequest(chatId);
            default:
                if (data.startsWith("rate_")) {
                    return handleRating(callbackQuery);
                }
        }
        return null;
    }

    // Baholashni qayta ishlash
    private SendMessage handleRating(CallbackQuery callbackQuery) {
        String rating = callbackQuery.getData().replace("rate_", "");
        int stars = Integer.parseInt(rating);
        String starsText = "⭐".repeat(stars);

        String text = String.format("Rahmat! Siz %s baho berdingiz!\n\nFikr-mulohazalaringizni yozib qoldiring:", starsText);

        return createSimpleMessage(callbackQuery.getMessage().getChatId(), text);
    }

    // Poll javobini qayta ishlash
    private void handlePollAnswer(PollAnswer pollAnswer) {
        Long userId = pollAnswer.getUser().getId();
        List<Integer> selectedOptions = pollAnswer.getOptionIds();

        logger.info(String.format("Foydalanuvchi %d poll javobini berdi: %s", userId, selectedOptions));
    }

    // Yordamchi metodlar
    private InlineKeyboardButton createInlineButton(String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callbackData);
        return button;
    }

    private SendMessage createSimpleMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        return message;
    }

    private SendMessage createErrorMessage(Long chatId, String errorText) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText("❌ " + errorText);
        return message;
    }

    private SendMessage createEchoMessage(Message message) {
        String response = String.format("Siz yozdingiz: \"%s\"\n\nKo'proq imkoniyatlar uchun /menu bosing", message.getText());
        return createSimpleMessage(message.getChatId(), response);
    }

    private UserSession getUserSession(Long chatId) {
        return userSessions.computeIfAbsent(chatId, k -> new UserSession());
    }

    // Qo'shimcha menyular
    private SendMessage createPollMenu(Long chatId) {
        String text = "So'rovnoma turlari:";

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("📊 Oddiy so'rovnoma", "create_poll"));
        rows.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🔙 Orqaga", "back_main"));
        rows.add(row2);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    private SendMessage createQuizMenu(Long chatId) {
        String text = "Test turlari:";

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("🧠 Bilim testi", "create_quiz"));
        rows.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🔙 Orqaga", "back_main"));
        rows.add(row2);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    private SendMessage createKeyboardMenu(Long chatId) {
        String text = "Klaviatura turlari:";

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("⌨️ Reply Klaviatura", "reply_keyboard"));
        rows.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🔙 Orqaga", "back_main"));
        rows.add(row2);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    private SendMessage createContactMenu(Long chatId) {
        String text = "Kontakt ma'lumotlari:";

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("📞 Telefon so'rash", "request_phone"));
        row1.add(createInlineButton("📍 Joylashuv so'rash", "request_location"));
        rows.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🔙 Orqaga", "back_main"));
        rows.add(row2);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    private SendMessage createGamesMenu(Long chatId) {
        String text = "O'yinlar:";

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("🎯 Tosh-Qaychi-Qog'oz", "game_rps"));
        row1.add(createInlineButton("🎲 Kubik", "game_dice"));
        rows.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🔙 Orqaga", "back_main"));
        rows.add(row2);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    private SendMessage createStatistics(Long chatId) {
        String text = """
                📊 *Statistika*
                
                👥 Foydalanuvchilar: 150
                📝 Xabarlar: 1,250
                ⭐ O'rtacha baho: 4.8
                🕐 Faol vaqt: 24/7
                """;

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setParseMode("Markdown");

        return message;
    }

    private SendMessage createSettings(Long chatId) {
        String text = "⚙️ Sozlamalar:";

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(createInlineButton("🔔 Bildirishnomalar", "settings_notifications"));
        row1.add(createInlineButton("🌐 Til", "settings_language"));
        rows.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(createInlineButton("🔙 Orqaga", "back_main"));
        rows.add(row2);

        keyboard.setKeyboard(rows);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(keyboard);

        return message;
    }

    private SendMessage createHelp(Long chatId) {
        String text = """
                ℹ️ *Yordam*
                
                Bu bot quyidagi imkoniyatlarni taqdim etadi:
                
                🔹 Interactive keyboard lar
                🔹 Poll va Quiz yaratish
                🔹 Kontakt va joylashuv so'rash
                🔹 Baholash tizimi
                🔹 Forma to'ldirish
                🔹 O'yinlar
                
                /menu - Asosiy menyuga qaytish
                """;

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setParseMode("Markdown");

        return message;
    }

    // Forma boshqaruvi
    private SendMessage startForm(Long chatId) {
        String text = "📝 Forma to'ldirish boshlanmoqda...\n\nIsmingizni kiriting:";

        UserSession session = getUserSession(chatId);
        session.setStep("name");
        session.setData(new HashMap<>());

        return createSimpleMessage(chatId, text);
    }

    private SendMessage handleFormStep(Message message, UserSession session) {
        Long chatId = message.getChatId();
        String text = message.getText();

        switch (session.getStep()) {
            case "name":
                session.getData().put("name", text);
                session.setStep("age");
                return createSimpleMessage(chatId, "Yoshingizni kiriting:");

            case "age":
                session.getData().put("age", text);
                session.setStep("city");
                return createSimpleMessage(chatId, "Qaysi shaharda yashaysiz?");

            case "city":
                session.getData().put("city", text);
                session.setStep("");

                // Forma natijasini ko'rsatish
                String result = String.format("""
                        ✅ *Forma to'ldirildi!*
                        
                        👤 Ism: %s
                        🎂 Yosh: %s
                        🏙️ Shahar: %s
                        
                        Rahmat!
                        """,
                        session.getData().get("name"),
                        session.getData().get("age"),
                        session.getData().get("city")
                );

                SendMessage resultMessage = new SendMessage();
                resultMessage.setChatId(chatId);
                resultMessage.setText(result);
                resultMessage.setParseMode("Markdown");

                return resultMessage;
        }
        return null;
    }

    @Override
    public String getBotUsername() {
        return BOT_USERNAME;
    }

    @Override
    public String getBotToken() {
        return BOT_TOKEN;
    }

    @Override
    public String getBotPath() {
        return webhookPath;
    }
}
