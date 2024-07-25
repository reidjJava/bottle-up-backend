package com.bottleup.backend.service;

import com.bottleup.backend.dto.leader_board.LeaderBoardDto;
import com.bottleup.backend.repositories.UpgradeRepository;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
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
        return userRepository.findTop100ByTokenBalanceAndLeague(league, PageRequest.of(0, 100))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(user -> upgradeRepository.findById(user.getUpgradeId())
                        .subscribeOn(Schedulers.boundedElastic())
                        .map(upgrade -> LeaderBoardDto.builder()
                                .name(user.getName())
                                .tokenBalance(user.getTokenBalance())
                                .league(upgrade.getName())
                                .build())
                );
    }
}
