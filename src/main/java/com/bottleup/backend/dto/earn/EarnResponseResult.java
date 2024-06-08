package com.bottleup.backend.dto.earn;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize
public record EarnResponseResult(Boolean success) { }