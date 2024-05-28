package com.bottleup.backend.service;

import com.bottleup.backend.dto.upgrade.UpgradeResponseResult;
import com.bottleup.backend.entities.Upgrade;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UpgradeRepository;
import com.bottleup.backend.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpgradeService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final UpgradeRepository upgradeRepository;

    @Transactional
    public UpgradeResponseResult upgradeToNextLevel() {
        User user = userService.getCurrentUserOrThrow();
        Upgrade currentUpgrade = user.getUpgrade();
        Upgrade nextUpgrade = getNextUpgrade(currentUpgrade);

        if (nextUpgrade != null && user.getTokenBalance() >= nextUpgrade.getPrice()) {
            user.setTokenBalance(user.getTokenBalance() - nextUpgrade.getPrice());
            user.setUpgrade(nextUpgrade);
            userRepository.save(user);
            return new UpgradeResponseResult(true);
        } else {
            throw new WebAppException("Insufficient funds or no next upgrade available", HttpStatus.BAD_REQUEST);
        }
    }

    public Upgrade getNextUpgrade(Upgrade currentUpgrade) {
        if (currentUpgrade == null) {
            // Если у пользователя нет текущего улучшения, берем первое улучшение по порядку
            return upgradeRepository.findFirstByOrderByUpgradeIdAsc().orElse(null);
        }

        // Ищем следующее улучшение по ID
        Optional<Upgrade> nextUpgradeOptional = upgradeRepository.findFirstByUpgradeIdGreaterThanOrderByUpgradeId(currentUpgrade.getUpgradeId());
        return nextUpgradeOptional.orElse(null);
    }
}
