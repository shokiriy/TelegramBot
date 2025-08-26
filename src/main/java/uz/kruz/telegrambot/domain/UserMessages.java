package uz.kruz.telegrambot.domain;

import jakarta.persistence.Column;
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
    private Long chatId;
    private String userTelegramId;
    private String firstName;
    private String username;
    private String text;
    @Column(nullable = false)
    private Boolean replied = false;
    @CreationTimestamp
    private LocalDateTime createdAt;
}
