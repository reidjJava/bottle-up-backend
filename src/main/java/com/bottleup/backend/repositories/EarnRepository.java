package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.Earn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EarnRepository extends JpaRepository<Earn, Long> {
}
