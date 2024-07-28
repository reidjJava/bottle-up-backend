package com.bottleup.backend.service;

import com.bottleup.backend.dto.leader_board.LeaderBoardDto;
import com.bottleup.backend.repositories.UpgradeRepository;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderBoardService {

    private final UserRepository userRepository;

    private final UpgradeRepository upgradeRepository;

    public Flux<LeaderBoardDto> getLeaderboard(String league) {
        return userRepository.findTop100ByTokenBalanceAndLeague(league)
                .subscribeOn(Schedulers.boundedElastic())
                .collectList()
                .flatMapMany(users -> Flux.fromIterable(users)
                        .flatMapSequential(user -> upgradeRepository.findById(user.getUpgradeId())
                                .subscribeOn(Schedulers.boundedElastic())
                                .map(upgrade -> LeaderBoardDto.builder()
                                        .name(user.getName())
                                        .telegramId(user.getTelegramId())
                                        .tokenBalance(user.getTokenBalance())
                                        .league(upgrade.getName())
                                        .build())
                        )
                );
    }
}
