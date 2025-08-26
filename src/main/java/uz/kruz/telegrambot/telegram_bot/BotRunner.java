package uz.kruz.telegrambot.telegram_bot;

import io.github.natanimn.BotClient;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BotRunner implements CommandLineRunner {
    private final BotListener botListener;

    @Override
    public void run(String... args) throws Exception {
        BotClient bot = KruzBot.getBot();

        bot.onMessage(filter -> filter.commands("start"), (context, msg) -> {
            botListener.onSendMessage(context, msg);
        });

        bot.onMessage(filter -> filter.commands("admin"), (context, message) -> {
            botListener.onPasswordMessage(context, message);

        });

//        bot.onMessage(filter -> filter.commands("admin"), (context, message) -> {
//            botListener.onStart(context, message);
//        });

        bot.onCallback(filter -> filter.callbackData("create_post"), (context, callbackQuery) -> {
            botListener.onCreatePost(context, callbackQuery);
        });

        bot.onCallback(filter -> filter.callbackData("view_messages"), (context, callbackQuery) -> {
            botListener.onViewMessages(context, callbackQuery);
        });

        bot.onCallback(filter -> filter.callbackData("reply_to_"), (context, callbackQuery) -> {
            botListener.onReplyButtonClicked(context, callbackQuery);
        });

        bot.onMessage(filter -> filter.text(),(context, message) -> {
            // Handle any text messages here if needed
            botListener.onEnterPassword(context, message);
            botListener.onSaveUserMessages(context, message);
            botListener.onAdminReply(context, message);
        });

        bot.startPolling();
    }
}
