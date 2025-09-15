package dev.feruzlabs.telegrambot.utils;


import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Telegram keyboard yaratish uchun utility class
 */
public class KeyboardUtils {

    /**
     * Inline keyboard yaratish
     *
     * @param buttons String[][] formatida tugmalar - [text, callbackData]
     * @return InlineKeyboardMarkup
     */
    public static InlineKeyboardMarkup createInlineKeyboard(String[]... buttons) {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        for (String[] buttonRow : buttons) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            for (int i = 0; i < buttonRow.length; i += 2) {
                if (i + 1 < buttonRow.length) {
                    InlineKeyboardButton button = new InlineKeyboardButton();
                    button.setText(buttonRow[i]);
                    button.setCallbackData(buttonRow[i + 1]);
                    row.add(button);
                }
            }
            if (!row.isEmpty()) {
                rows.add(row);
            }
        }

        keyboard.setKeyboard(rows);
        return keyboard;
    }

    /**
     * URL tugmalari bilan inline keyboard
     *
     * @param buttons String[][] formatida - [text, url]
     * @return InlineKeyboardMarkup
     */
    public static InlineKeyboardMarkup createUrlKeyboard(String[]... buttons) {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        for (String[] buttonRow : buttons) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            for (int i = 0; i < buttonRow.length; i += 2) {
                if (i + 1 < buttonRow.length) {
                    InlineKeyboardButton button = new InlineKeyboardButton();
                    button.setText(buttonRow[i]);
                    button.setUrl(buttonRow[i + 1]);
                    row.add(button);
                }
            }
            if (!row.isEmpty()) {
                rows.add(row);
            }
        }

        keyboard.setKeyboard(rows);
        return keyboard;
    }

    /**
     * Aralash inline keyboard (callback va URL)
     */
    public static InlineKeyboardMarkup createMixedInlineKeyboard() {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-qator: Callback tugmalar
        List<InlineKeyboardButton> row1 = new ArrayList<>();

        InlineKeyboardButton callbackBtn1 = new InlineKeyboardButton();
        callbackBtn1.setText("📊 Statistika");
        callbackBtn1.setCallbackData("stats");

        InlineKeyboardButton callbackBtn2 = new InlineKeyboardButton();
        callbackBtn2.setText("⚙️ Sozlamalar");
        callbackBtn2.setCallbackData("settings");

        row1.add(callbackBtn1);
        row1.add(callbackBtn2);
        rows.add(row1);

        // 2-qator: URL tugma
        List<InlineKeyboardButton> row2 = new ArrayList<>();

        InlineKeyboardButton urlBtn = new InlineKeyboardButton();
        urlBtn.setText("🌐 Veb-sayt");
        urlBtn.setUrl("https://example.com");

        row2.add(urlBtn);
        rows.add(row2);

        // 3-qator: Switch inline tugma
        List<InlineKeyboardButton> row3 = new ArrayList<>();

        InlineKeyboardButton switchBtn = new InlineKeyboardButton();
        switchBtn.setText("📤 Ulashish");
        switchBtn.setSwitchInlineQuery("Bu botni sinab ko'ring!");

        row3.add(switchBtn);
        rows.add(row3);

        keyboard.setKeyboard(rows);
        return keyboard;
    }

    /**
     * Reply keyboard yaratish
     *
     * @param buttons String[][] formatida tugmalar
     * @param oneTime Bir martalik keyboard
     * @param resize Keyboard o'lchamini o'zgartirish
     * @return ReplyKeyboardMarkup
     */
    public static ReplyKeyboardMarkup createReplyKeyboard(boolean oneTime, boolean resize, String[]... buttons) {
        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        List<KeyboardRow> rows = new ArrayList<>();

        for (String[] buttonRow : buttons) {
            KeyboardRow row = new KeyboardRow();
            for (String buttonText : buttonRow) {
                row.add(new KeyboardButton(buttonText));
            }
            rows.add(row);
        }

        keyboard.setKeyboard(rows);
        keyboard.setOneTimeKeyboard(oneTime);
        keyboard.setResizeKeyboard(resize);

        return keyboard;
    }

    /**
     * Kontakt va joylashuv so'rash klaviaturasi
     */
    public static ReplyKeyboardMarkup createContactLocationKeyboard() {
        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        List<KeyboardRow> rows = new ArrayList<>();

        // 1-qator: Kontakt va joylashuv
        KeyboardRow row1 = new KeyboardRow();

        KeyboardButton contactBtn = new KeyboardButton("📞 Kontakt ulashish");
        contactBtn.setRequestContact(true);

        KeyboardButton locationBtn = new KeyboardButton("📍 Joylashuv ulashish");
        locationBtn.setRequestLocation(true);

        row1.add(contactBtn);
        row1.add(locationBtn);
        rows.add(row1);

        // 2-qator: Bekor qilish
        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("❌ Bekor qilish"));
        rows.add(row2);

        keyboard.setKeyboard(rows);
        keyboard.setOneTimeKeyboard(true);
        keyboard.setResizeKeyboard(true);

        return keyboard;
    }

    /**
     * Raqamli klaviatura (1-9)
     */
    public static InlineKeyboardMarkup createNumericKeyboard() {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 1-3 raqamlar
        for (int i = 1; i <= 9; i += 3) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            for (int j = 0; j < 3 && (i + j) <= 9; j++) {
                InlineKeyboardButton button = new InlineKeyboardButton();
                button.setText(String.valueOf(i + j));
                button.setCallbackData("num_" + (i + j));
                row.add(button);
            }
            rows.add(row);
        }

        // 0 va bekor qilish
        List<InlineKeyboardButton> lastRow = new ArrayList<>();

        InlineKeyboardButton zeroBtn = new InlineKeyboardButton();
        zeroBtn.setText("0");
        zeroBtn.setCallbackData("num_0");

        InlineKeyboardButton cancelBtn = new InlineKeyboardButton();
        cancelBtn.setText("❌ Bekor qilish");
        cancelBtn.setCallbackData("cancel");

        lastRow.add(zeroBtn);
        lastRow.add(cancelBtn);
        rows.add(lastRow);

        keyboard.setKeyboard(rows);
        return keyboard;
    }

    /**
     * Baholash klaviaturasi
     */
    public static InlineKeyboardMarkup createRatingKeyboard() {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Yulduzcha tugmalar
        List<InlineKeyboardButton> row = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            InlineKeyboardButton button = new InlineKeyboardButton();
            button.setText("⭐".repeat(i));
            button.setCallbackData("rate_" + i);
            row.add(button);
        }
        rows.add(row);

        keyboard.setKeyboard(rows);
        return keyboard;
    }

    /**
     * Til tanlash klaviaturasi
     */
    public static InlineKeyboardMarkup createLanguageKeyboard() {
        return createInlineKeyboard(
                new String[]{"🇺🇿 O'zbek", "lang_uz", "🇷🇺 Русский", "lang_ru"},
                new String[]{"🇺🇸 English", "lang_en", "🔙 Orqaga", "back"}
        );
    }

    /**
     * Tasdiqlash klaviaturasi
     */
    public static InlineKeyboardMarkup createConfirmationKeyboard() {
        return createInlineKeyboard(
                new String[]{"✅ Ha", "confirm_yes", "❌ Yo'q", "confirm_no"}
        );
    }

    /**
     * Navigatsiya klaviaturasi
     */
    public static InlineKeyboardMarkup createNavigationKeyboard(int currentPage, int totalPages) {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row = new ArrayList<>();

        // Oldingi sahifa
        if (currentPage > 1) {
            InlineKeyboardButton prevBtn = new InlineKeyboardButton();
            prevBtn.setText("⬅️ Oldingi");
            prevBtn.setCallbackData("page_" + (currentPage - 1));
            row.add(prevBtn);
        }

        // Joriy sahifa
        InlineKeyboardButton currentBtn = new InlineKeyboardButton();
        currentBtn.setText(currentPage + "/" + totalPages);
        currentBtn.setCallbackData("current_page");
        row.add(currentBtn);

        // Keyingi sahifa
        if (currentPage < totalPages) {
            InlineKeyboardButton nextBtn = new InlineKeyboardButton();
            nextBtn.setText("Keyingi ➡️");
            nextBtn.setCallbackData("page_" + (currentPage + 1));
            row.add(nextBtn);
        }

        rows.add(row);
        keyboard.setKeyboard(rows);
        return keyboard;
    }

    /**
     * Admin klaviaturasi
     */
    public static InlineKeyboardMarkup createAdminKeyboard() {
        return createInlineKeyboard(
                new String[]{"👥 Foydalanuvchilar", "admin_users", "📊 Statistika", "admin_stats"},
                new String[]{"📢 Xabar yuborish", "admin_broadcast", "⚙️ Sozlamalar", "admin_settings"},
                new String[]{"🔙 Asosiy menyu", "back_main"}
        );
    }

    /**
     * O'yin klaviaturasi
     */
    public static InlineKeyboardMarkup createGameKeyboard() {
        return createInlineKeyboard(
                new String[]{"🎯 Tosh-Qaychi-Qog'oz", "game_rps", "🎲 Kubik", "game_dice"},
                new String[]{"🎰 Kazino", "game_casino", "⚽ Futbol", "game_football"},
                new String[]{"🔙 Orqaga", "back_main"}
        );
    }
}