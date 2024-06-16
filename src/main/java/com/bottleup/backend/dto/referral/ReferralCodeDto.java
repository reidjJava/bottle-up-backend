package com.bottleup.backend.dto.referral;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReferralCodeDto(@JsonProperty("referral_code") String referralCode) { }
