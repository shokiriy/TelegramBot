package uz.kruz.telegrambot.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
public class Account {
    @Id
    private Long id;
    private String name;
    private String surname;
    private String username;
    private String telegramId;
    private Status status;
    @CreationTimestamp
    private LocalDateTime joinedAt;
}
