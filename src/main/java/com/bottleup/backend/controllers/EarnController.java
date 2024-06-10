package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.earn.EarnDto;
import com.bottleup.backend.dto.earn.EarnResponseResult;
import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.dto.earn.TaskType;
import com.bottleup.backend.service.EarnService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "earn/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class EarnController {

    private final EarnService earnService;

    @PostMapping("/check_task")
    public ResponseEntity<EarnResponseResult> checkTask(@RequestBody TaskDto taskDto) {
        return ResponseEntity.ok(earnService.checkTask(taskDto));
    }

    @GetMapping("/list")
    public ResponseEntity<List<EarnDto>> list() {
        return ResponseEntity.ok(earnService.earnList());
    }
}
