package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByTelegramId(Long telegramId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.followingCode = :followingCode")
    int countByFollowingCode(String followingCode);

    Optional<User> findByInvitationCode(String invitationCode);
}
