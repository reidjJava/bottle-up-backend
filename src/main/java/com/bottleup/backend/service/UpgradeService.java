package com.bottleup.backend.service;

import com.bottleup.backend.dto.upgrade.Upgrade;
import com.bottleup.backend.dto.upgrade.UpgradeResponseResult;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpgradeService {

    private final UserRepository userRepository;
    private final UserService userService;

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
            throw new WebAppException("Insufficient funds", HttpStatus.BAD_REQUEST);
        }
    }

    public Upgrade getNextUpgrade(Upgrade currentUpgrade) {
        Upgrade[] upgrades = Upgrade.values();
        for (int i = 0; i < upgrades.length - 1; i++) {
            if (upgrades[i] == currentUpgrade) {
                return upgrades[i + 1];
            }
        }
        return null;
    }
}
