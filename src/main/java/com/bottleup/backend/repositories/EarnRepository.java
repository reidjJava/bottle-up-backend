package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.Earn;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EarnRepository extends JpaRepository<Earn, Long> {

    @NotNull
    List<Earn> findAll(@NotNull Sort sort);
}
