
package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.ExchangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "exchange/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ExchangeController {

    private final ExchangeService exchangeService;

    @PostMapping("/exchange_bottles")
    public ResponseEntity<UserInfo> exchangeBottles(@RequestBody String bottlesAsString) {
        try {
            double bottles = Double.parseDouble(bottlesAsString);
            return ResponseEntity.ok(exchangeService.exchangeBottlesForTokens(bottles));
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
