package uz.kruz.telegrambot.telegram_bot;

import io.github.natanimn.BotContext;
import io.github.natanimn.types.keyboard.InlineKeyboardButton;
import io.github.natanimn.types.keyboard.InlineKeyboardMarkup;

public class BotMenu {

    public static void startMenu(BotContext context, long chatId) {
        InlineKeyboardMarkup inlineMarkup = new InlineKeyboardMarkup();
        inlineMarkup.addKeyboard(
                new InlineKeyboardButton("\uD83E\uDD7E Create Post", "create_post"),
                new InlineKeyboardButton("\uD83D\uDED2 View Messages", "view_messages")
        );
        context.sendMessage(chatId, "Press one button").replyMarkup(inlineMarkup).exec();
    }
}
