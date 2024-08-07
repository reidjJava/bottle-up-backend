package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.DailyReward;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface DailyRewardRepository extends ReactiveCrudRepository<DailyReward, Long>  {
}
