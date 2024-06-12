package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.leader_board.LeaderDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "leader_board/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class LeaderBoardController {

    private final UserService userService;

    @GetMapping("/top_users")
    public ResponseEntity<List<LeaderDto>> getLeaderBoard(@RequestParam String league) {
        return ResponseEntity.ok(userService.getLeaderboard(league));
    }
}
