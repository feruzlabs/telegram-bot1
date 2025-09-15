package dev.feruzlabs.telegrambot;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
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

public class InteractiveTelegramBot extends TelegramLongPollingBot {

    private final String BOT_TOKEN = "6881243514:AAHjELoN0fmpR3hZaaZ19eat9DCrMvYTb30";
    private final String BOT_USERNAME = "testa_linux_system_bot"; // O'z bot username ingizni kiriting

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
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasMessage()) {
                handleMessage(update.getMessage());
            } else if (update.hasCallbackQuery()) {
                handleCallbackQuery(update.getCallbackQuery());
            } else if (update.hasPollAnswer()) {
                handlePollAnswer(update.getPollAnswer());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleMessage(Message message) throws TelegramApiException {
        Long chatId = message.getChatId();
        String text = message.getText();

        if (text == null) return;

        if (text.startsWith("/")) {
            handleCommands(message);
        } else {
            handleTextInput(message);
        }
    }

    private void handleCommands(Message message) throws TelegramApiException {
        Long chatId = message.getChatId();
        String command = message.getText().split(" ")[0].substring(1);

        switch (command) {
            case "start":
            case "menu":
                sendMainMenu(chatId);
                break;
            case "poll":
                sendPoll(chatId);
                break;
            case "quiz":
                sendQuiz(chatId);
                break;
            case "contact":
                requestContact(chatId);
                break;
            case "location":
                requestLocation(chatId);
                break;
            case "rating":
                sendRatingKeyboard(chatId);
                break;
            case "keyboard":
                sendReplyKeyboard(chatId);
                break;
            case "remove":
                removeKeyboard(chatId);
                break;
            default:
                sendMessage(chatId, "Noma'lum buyruq. /menu bosing.");
        }
    }

    // Asosiy menyu
    private void sendMainMenu(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    // Inline button yaratish yordamchi metodi
    private InlineKeyboardButton createInlineButton(String text, String callbackData) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setCallbackData(callbackData);
        return button;
    }

    // URL button yaratish
    private InlineKeyboardButton createUrlButton(String text, String url) {
        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(text);
        button.setUrl(url);
        return button;
    }

    // Poll yuborish
    private void sendPoll(Long chatId) throws TelegramApiException {
        SendPoll poll = new SendPoll();
        poll.setChatId(chatId);
        poll.setQuestion("Sizning sevimli dasturlash tilingiz qaysi?");

        List<String> options = Arrays.asList(
                "Python", "JavaScript", "Java", "Go", "C++", "Boshqa"
        );
        poll.setOptions(options);
        poll.setIsAnonymous(false);
//        poll.setAllowsMultipleAnswers(false);

        execute(poll);
    }

    // Quiz yuborish
    private void sendQuiz(Long chatId) throws TelegramApiException {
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
        quiz.setCorrectOptionId(0); // "Java Virtual Machine" to'g'ri javob
        quiz.setExplanation("JVM - Java Virtual Machine, Java kodlarini ishga tushiruvchi virtual mashina.");
        quiz.setIsAnonymous(false);

        execute(quiz);
    }

    // Baholash klaviaturasi
    private void sendRatingKeyboard(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    // Reply klaviatura
    private void sendReplyKeyboard(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    // Klaviaturani olib tashlash
    private void removeKeyboard(Long chatId) throws TelegramApiException {
        String text = "Klaviatura yashirildi!";

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setReplyMarkup(new ReplyKeyboardRemove(true));

        execute(message);
    }

    // Kontakt so'rash
    private void requestContact(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    // Joylashuv so'rash
    private void requestLocation(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    // Matn kiritishlarni qayta ishlash
    private void handleTextInput(Message message) throws TelegramApiException {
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
                    sendMessage(chatId, responseText);
                }
                break;
            case "📍 Joylashuvni yuborish":
                if (message.getLocation() != null) {
                    String responseText = String.format(
                            "Joylashuv qabul qilindi:\n🌍 Lat: %f, Lon: %f",
                            message.getLocation().getLatitude(),
                            message.getLocation().getLongitude()
                    );
                    sendMessage(chatId, responseText);
                }
                break;
            case "📊 Statistika":
                sendStatistics(chatId);
                break;
            case "⚙️ Sozlamalar":
                sendSettings(chatId);
                break;
            case "🔙 Asosiy menyu":
                sendMainMenu(chatId);
                break;
            case "❌ Klaviaturani yashirish":
                removeKeyboard(chatId);
                break;
            default:
                // Foydalanuvchi sessiyasini tekshirish
                UserSession session = getUserSession(chatId);
                if (!session.getStep().isEmpty()) {
                    handleFormStep(message, session);
                } else {
                    sendEchoMessage(message);
                }
        }
    }

    // Callback query larni qayta ishlash
    private void handleCallbackQuery(CallbackQuery callbackQuery) throws TelegramApiException {
        Long chatId = callbackQuery.getMessage().getChatId();
        String data = callbackQuery.getData();

        // Loading javobini yuborish
        AnswerCallbackQuery answer = new AnswerCallbackQuery();
        answer.setCallbackQueryId(callbackQuery.getId());
        execute(answer);

        switch (data) {
            case "poll_menu":
                sendPollMenu(chatId);
                break;
            case "quiz_menu":
                sendQuizMenu(chatId);
                break;
            case "rating_menu":
                sendRatingKeyboard(chatId);
                break;
            case "form_menu":
                startForm(chatId);
                break;
            case "keyboard_menu":
                sendKeyboardMenu(chatId);
                break;
            case "contact_menu":
                sendContactMenu(chatId);
                break;
            case "games_menu":
                sendGamesMenu(chatId);
                break;
            case "back_main":
                sendMainMenu(chatId);
                break;
            case "help":
                sendHelp(chatId);
                break;
            case "create_poll":
                sendPoll(chatId);
                break;
            case "create_quiz":
                sendQuiz(chatId);
                break;
            case "reply_keyboard":
                sendReplyKeyboard(chatId);
                break;
            case "request_phone":
                requestContact(chatId);
                break;
            case "request_location":
                requestLocation(chatId);
                break;
            default:
                if (data.startsWith("rate_")) {
                    handleRating(callbackQuery);
                }
        }
    }

    // Baholashni qayta ishlash
    private void handleRating(CallbackQuery callbackQuery) throws TelegramApiException {
        String rating = callbackQuery.getData().replace("rate_", "");
        int stars = Integer.parseInt(rating);
        String starsText = "⭐".repeat(stars);

        String text = String.format("Rahmat! Siz %s baho berdingiz!\n\nFikr-mulohazalaringizni yozib qoldiring:", starsText);

        sendMessage(callbackQuery.getMessage().getChatId(), text);

        // Success callback
        AnswerCallbackQuery answer = new AnswerCallbackQuery();
        answer.setCallbackQueryId(callbackQuery.getId());
        answer.setText("Baholash saqlandi!");
        execute(answer);
    }

    // Poll javobini qayta ishlash
    private void handlePollAnswer(PollAnswer pollAnswer) {
        Long userId = pollAnswer.getUser().getId();
        List<Integer> selectedOptions = pollAnswer.getOptionIds();

        System.out.printf("Foydalanuvchi %d poll javobini berdi: %s%n", userId, selectedOptions);
    }

    // Foydalanuvchi sessiyasini olish
    private UserSession getUserSession(Long chatId) {
        return userSessions.computeIfAbsent(chatId, k -> new UserSession());
    }

    // Oddiy xabar yuborish
    private void sendMessage(Long chatId, String text) throws TelegramApiException {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        execute(message);
    }

    // Echo xabar
    private void sendEchoMessage(Message message) throws TelegramApiException {
        String response = String.format("Siz yozdingiz: \"%s\"\n\nKo'proq imkoniyatlar uchun /menu bosing", message.getText());
        sendMessage(message.getChatId(), response);
    }

    // Qo'shimcha menyular
    private void sendPollMenu(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    private void sendQuizMenu(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    private void sendKeyboardMenu(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    private void sendContactMenu(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    private void sendGamesMenu(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    private void sendStatistics(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    private void sendSettings(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    private void sendHelp(Long chatId) throws TelegramApiException {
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

        execute(message);
    }

    // Forma boshqaruvi
    private void startForm(Long chatId) throws TelegramApiException {
        String text = "📝 Forma to'ldirish boshlanmoqda...\n\nIsmingizni kiriting:";

        UserSession session = getUserSession(chatId);
        session.setStep("name");
        session.setData(new HashMap<>());

        sendMessage(chatId, text);
    }

    private void handleFormStep(Message message, UserSession session) throws TelegramApiException {
        Long chatId = message.getChatId();
        String text = message.getText();

        switch (session.getStep()) {
            case "name":
                session.getData().put("name", text);
                session.setStep("age");
                sendMessage(chatId, "Yoshingizni kiriting:");
                break;

            case "age":
                session.getData().put("age", text);
                session.setStep("city");
                sendMessage(chatId, "Qaysi shaharda yashaysiz?");
                break;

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

                execute(resultMessage);
                break;
        }
    }

    @Override
    public String getBotUsername() {
        return BOT_USERNAME;
    }

    @Override
    public String getBotToken() {
        if (BOT_TOKEN == null || BOT_TOKEN.isEmpty()) {
            throw new IllegalStateException("TELEGRAM_BOT_TOKEN environment variable is not set");
        }
        return BOT_TOKEN;
    }
}