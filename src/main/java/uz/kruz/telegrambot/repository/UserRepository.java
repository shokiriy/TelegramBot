package uz.kruz.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.kruz.telegrambot.domain.Account;

import java.util.Optional;

public interface UserRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findByTelegramId(String telegramId);
}
