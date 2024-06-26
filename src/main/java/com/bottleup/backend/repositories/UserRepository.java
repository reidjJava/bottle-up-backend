package com.bottleup.backend.repositories;

import com.bottleup.backend.dto.user.UserStatsByCountry;
import com.bottleup.backend.entities.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Date;

public interface UserRepository extends ReactiveCrudRepository<User, Long> {

    @Query("SELECT * FROM users WHERE telegram_id = :telegramId")
    Mono<User> findByTelegramId(String telegramId);

    @Query("SELECT u.* FROM users u JOIN upgrades up ON u.upgrade_id = up.id WHERE up.name = :league ORDER BY u.token_balance DESC")
    Flux<User> findUsersInLeagueOrderedByTokenBalance(@Param("league") String league);

    @Query("SELECT * FROM users u JOIN upgrades up ON u.upgrade_id = up.id WHERE up.name = :league ORDER BY u.token_balance DESC LIMIT 100")
    Flux<User> findTop100ByTokenBalanceAndLeague(String league, Pageable pageable);

    Mono<User> findByInvitationCode(String invitationCode);

    @Query("SELECT * FROM users u WHERE u.following_code = :followingCode")
    Flux<User> findAllByFollowingCode(@Param("followingCode") String followingCode);

    @Query("SELECT COUNT(*) FROM users WHERE following_code = :followingCode")
    Mono<Integer> countByFollowingCode(String followingCode);

    Mono<Long> countUsersByFollowingCodeIsNotNull();

    @Query("SELECT COALESCE(SUM(u.bottles), 0) FROM users u")
    Mono<Float> getTotalBottles();

    @Query("SELECT COALESCE(SUM(u.token_balance), 0) FROM users u")
    Mono<Long> getTotalTokenBalance();

    @Query("SELECT country_code, COUNT(*) AS user_count FROM users GROUP BY country_code")
    Flux<UserStatsByCountry> countUsersByCountry();

    @Query("INSERT INTO user_complete_earns (user_id, earn_id) VALUES (:userId, :earnId)")
    Mono<Void> insertUserCompleteEarn(@Param("userId") Long userId, @Param("earnId") Long earnId);

    @Query("SELECT EXISTS(SELECT 1 FROM user_complete_earns WHERE user_id = :userId AND earn_id = :taskId)")
    Mono<Boolean> isTaskCompletedByUser(@Param("userId") Long userId, @Param("taskId") Long taskId);

    @Query("SELECT COUNT(*) FROM users u WHERE u.following_code = :followingCode AND u.registration_date >= :registrationDate")
    Mono<Long> countReferralsRegisteredAfter(@Param("followingCode") String followingCode, @Param("registrationDate") Date registrationDate);
}
