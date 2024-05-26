package com.bottleup.backend.dto.referal;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record ReferralCodeDto(@JsonProperty("referral_code") String referralCode) { }
