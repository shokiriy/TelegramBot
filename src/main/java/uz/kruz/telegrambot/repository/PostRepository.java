package uz.kruz.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.kruz.telegrambot.domain.Post;
import uz.kruz.telegrambot.domain.PostStatus;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, String> {
    Optional<Post> findByStatusAndChatId(PostStatus status, Long chatId);
    List<Post> findAllByStatus(PostStatus status);
}
