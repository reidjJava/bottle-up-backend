package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByTelegramId(Long telegramId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.followingCode = :followingCode")
    int countByFollowingCode(String followingCode);

    @Query("SELECT u from User u WHERE u.followingCode IN :followingCode")
    List<User> findAllByFollowingCode(String followingCode);

    Optional<User> findByInvitationCode(String invitationCode);

    @Query("SELECT u FROM User u ORDER BY u.tokenBalance DESC LIMIT 100")
    List<User> findTop100ByTokenBalance();

    @Query("SELECT u FROM User u WHERE u.upgrade.name = :league ORDER BY u.tokenBalance DESC")
    List<User> findTop100ByTokenBalanceAndLeague(@Param("league") String league, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.upgrade.name = :league ORDER BY u.tokenBalance DESC")
    List<User> findUsersInLeagueOrderedByTokenBalance(@Param("league") String league);
}
