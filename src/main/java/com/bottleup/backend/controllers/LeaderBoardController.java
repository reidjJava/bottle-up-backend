package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.leader_board.LeaderBoardDto;
import com.bottleup.backend.service.LeaderBoardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping(path = "leader_board/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class LeaderBoardController {

    private final LeaderBoardService leaderBoardService;

    @GetMapping("/top_users")
    public Flux<LeaderBoardDto> getLeaderBoard(@RequestParam String league) {
        return leaderBoardService.getLeaderboard(league);
    }
}
