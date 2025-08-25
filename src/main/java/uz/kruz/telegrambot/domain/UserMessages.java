package uz.kruz.telegrambot.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
public class UserMessages {
    @Id
    private String id;
    private String chatId;
    private String userTelegramId;
    private String text;
    @CreationTimestamp
    private LocalDateTime createdAt;
}
