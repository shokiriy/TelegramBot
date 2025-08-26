package uz.kruz.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.kruz.telegrambot.domain.Post;
import uz.kruz.telegrambot.domain.PostStatus;
import uz.kruz.telegrambot.domain.UserMessages;

import java.util.List;
import java.util.Optional;

public interface UserMessageRepository extends JpaRepository<UserMessages, String> {
    List<UserMessages> findByChatId(Long chatId);
    List<UserMessages> findByUserTelegramId(String userTelegramId);
}
