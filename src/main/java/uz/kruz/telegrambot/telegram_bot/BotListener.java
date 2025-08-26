package uz.kruz.telegrambot.telegram_bot;

import io.github.natanimn.BotContext;
import io.github.natanimn.enums.ParseMode;
import io.github.natanimn.types.keyboard.InlineKeyboardButton;
import io.github.natanimn.types.keyboard.InlineKeyboardMarkup;
import io.github.natanimn.types.updates.CallbackQuery;
import io.github.natanimn.types.updates.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import uz.kruz.telegrambot.domain.*;
import uz.kruz.telegrambot.repository.PostRepository;
import uz.kruz.telegrambot.repository.UserMessageRepository;
import uz.kruz.telegrambot.repository.UserRepository;

import java.util.*;

@Component
@RequiredArgsConstructor
public class BotListener {
    private final PostRepository postRepository;
    private final UserMessageRepository userMessageRepository;
    private final UserRepository userRepository;
    private static final String ADMIN_PASSWORD = "12345";
    private final Map<Long, Status> userStates = new HashMap<>();
    private final Map<Long, String> pendingReplies = new HashMap<>();

    public void onStart(BotContext context, Message message) {
        BotMenu.startMenu(context, message.chat.id);
    }

    public void onSendMessage(BotContext context, Message message) {
        creatingAccount(context, message);
        context.sendMessage(message.chat.id, "Welcome! Send me a message").exec();

    }

    public void onPasswordMessage(BotContext context, Message message) {
        userStates.put(message.chat.id, Status.ENTERING_PASSWORD);
        context.sendMessage(message.chat.id, "Please enter password").exec();
    }

    public void onEnterPassword(BotContext context, Message message) {
        Long chatId = message.chat.id;

        if (userStates.get(chatId) == Status.ENTERING_PASSWORD){
            if (message.text.equals(ADMIN_PASSWORD)) {
                userStates.put(chatId, Status.ENTERED_PASSWORD);
                onStart(context, message);
            } else {
                context.sendMessage(chatId, "Wrong password! Try again.").exec();
            }
        }
    }

    public void creatingAccount(BotContext context, Message message){
        io.github.natanimn.types.chat_and_user.User telegramUser = message.from;
        Optional<Account> existingUser = userRepository.findByTelegramId(String.valueOf(telegramUser.id));
        if (existingUser.isEmpty()) {
            Account user = new Account();
            user.setId((long) telegramUser.id.intValue()); // careful: id is Long
            user.setName(telegramUser.first_name);
            user.setSurname(telegramUser.last_name);
            user.setUsername(telegramUser.username);
            user.setTelegramId(String.valueOf(telegramUser.id));

            userRepository.save(user);
        }

        context.sendMessage(message.chat.id, "You are now registered").exec();
    }

    public void onCreatePost(BotContext context, CallbackQuery callbackQuery) {
        // Logic for creating a post
        if (postRepository.findByStatusAndChatId(PostStatus.NEW, callbackQuery.message.chat.id).isEmpty()) {
            Post post = new Post();
            post.setId(UUID.randomUUID().toString());
            post.setChatId(callbackQuery.message.chat.id);
            post.setStatus(PostStatus.NEW);
            post.setFirstName(callbackQuery.from.first_name);
            post.setLastName(callbackQuery.from.last_name);
            post.setUsername(callbackQuery.from.username);
            postRepository.save(post);
        }
        context.sendMessage(callbackQuery.message.chat.id, "Creating a post...\n Enter title:").exec();
    }

    public void onSaveUserMessages(BotContext context, Message message) {
        io.github.natanimn.types.chat_and_user.User telegramUser = message.from;

            UserMessages userMessages = new UserMessages();
            userMessages.setId(UUID.randomUUID().toString());
            userMessages.setChatId(message.chat.id);
            userMessages.setUserTelegramId(String.valueOf(telegramUser.id));
            userMessages.setFirstName(message.from.first_name);
            userMessages.setUsername(message.from.username);
            userMessages.setText(message.text);

            userMessageRepository.save(userMessages);
    }

    public void onViewMessages(BotContext context, CallbackQuery callbackQuery) {
        List<UserMessages> messages = userMessageRepository.findAll();

        if (messages.isEmpty()) {
            context.sendMessage(callbackQuery.message.chat.id, "No messages found.").exec();
            return;
        }

        for (UserMessages msg : messages) {
            String text = "From: " + msg.getFirstName() +
                    (msg.getUsername() != null ? " (@" + msg.getUsername() + ")" : "") +
                    "\nMessage: " + msg.getText() +
                    "\nReplied: " + (Boolean.TRUE.equals(msg.getReplied()) ? "Yes" : "No");

            InlineKeyboardMarkup inlineMarkup = new InlineKeyboardMarkup();
            inlineMarkup.addKeyboard(
                    new InlineKeyboardButton("Reply", "reply_to_" + msg.getId())
            );

            context.sendMessage(callbackQuery.message.chat.id, text)
                    .replyMarkup(inlineMarkup)
                    .exec();
        }
    }

    public void onMessage(BotContext context, Message message) {
        Long adminId = message.from.id;

        if (pendingReplies.containsKey(adminId)) {
            Long msgId = Long.valueOf(pendingReplies.remove(adminId)); // clear state
            UserMessages userMsg = userMessageRepository.findById(String.valueOf(msgId)).orElse(null);

            if (userMsg != null) {
                // send reply back to original user
                context.sendMessage(userMsg.getUserTelegramId(),
                        "Reply from Admin:\n" + message.text).exec();

                // update DB
                userMsg.setReplied(true);
                userMessageRepository.save(userMsg);

                // confirm to admin
                context.sendMessage(adminId, "Reply sent successfully.").exec();
            } else {
                context.sendMessage(adminId, "Message not found.").exec();
            }
            return;
        }

        // (else: normal message handling)
    }



    public void onReplyButtonClicked(BotContext context, CallbackQuery callbackQuery) {
        String data = callbackQuery.data; // e.g., "reply_to_123e4567"
        String messageId = data.replace("reply_to_", "");

        // Save temporarily which message admin wants to reply
        pendingReplies.put(callbackQuery.from.id, messageId);

        context.sendMessage(callbackQuery.message.chat.id,
                "Please type your reply for message ID: " + messageId).exec();
    }

    public void onAdminReply(BotContext context, Message message) {
        Long adminId = message.from.id;
        if (!pendingReplies.containsKey(adminId)) return; // not replying

        String messageId = pendingReplies.get(adminId);
        Optional<UserMessages> userMessageOpt = userMessageRepository.findById(messageId);

        if (userMessageOpt.isPresent()) {
            UserMessages userMsg = userMessageOpt.get();

            // send reply back to user
            context.sendMessage(userMsg.getChatId(), "Admin reply: " + message.text).exec();

            // mark as replied
            userMsg.setReplied(true);
            userMessageRepository.save(userMsg);

            context.sendMessage(message.chat.id, "Reply sent.").exec();
        } else {
            context.sendMessage(message.chat.id, "Original message not found!").exec();
        }

        // remove from pending
        pendingReplies.remove(adminId);
    }


    public void onEnterPostData(BotContext context, Message message) {
        Optional<Post> postOptional = postRepository.findByStatusAndChatId(PostStatus.NEW, message.chat.id);
        if (postOptional.isPresent()) {
            Post post = postOptional.get();
            if (post.getTitle() == null) {
                post.setTitle(message.text);
                postRepository.save(post);
                context.sendMessage(message.chat.id, "Enter content:").exec();
            } else if (post.getContent() == null) {
                post.setContent(message.text);
                post.setStatus(PostStatus.PUBLISHED);
                postRepository.save(post);
                StringBuilder text = new StringBuilder("Post created successfully!");
                text.append("\nTitle: ").append(post.getTitle());
                text.append("\nContent: ").append(post.getContent());
                context.sendMessage(message.chat.id, text.toString()).exec();
                BotMenu.startMenu(context, message.chat.id);
            }
        }
    }

    public void onViewPosts(BotContext context, CallbackQuery callbackQuery) {
        List<Post> posts = postRepository.findAllByStatus(PostStatus.PUBLISHED);
        StringBuilder text = new StringBuilder();
        for (Post post : posts) {
            text.append("<b>Title:</b> ").append("<i>").append(post.getTitle()).append("</i>");
            text.append("\n<b>Content:</b> ").append("<i>").append(post.getContent()).append("</i>");
            text.append("\n<b>Author:</b> ").append(post.getFirstName()).append(" ").append(post.getLastName());
            if (post.getUsername() != null) {
                text.append(" (@").append(post.getUsername()).append(")");
            }
            text.append("\n\n");
        }

        context.sendMessage(callbackQuery.message.chat.id, text.toString())
                .parseMode(ParseMode.HTML)
                .exec();
        BotMenu.startMenu(context, callbackQuery.message.chat.id);
    }

}
