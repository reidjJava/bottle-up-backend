package com.bottleup.backend.dto.upgrade;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize
public record UpgradeResponseResult(Boolean success) { }
