package uz.kruz.telegrambot.telegram_bot;

import io.github.natanimn.BotClient;

public class KruzBot {
    private static BotClient botClient;

    private KruzBot() {
    }

    public static BotClient getBot() {
        if (botClient == null) {
            String TOKEN = "8245546687:AAFQgH7xOpXcezeTBitRh-rI8AP_zfRc1lU";
            return new BotClient(TOKEN);
        }
        return botClient;
    }
}
