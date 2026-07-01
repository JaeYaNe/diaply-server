package com.diaply.fcm.dto;

import jakarta.validation.constraints.NotBlank;

public record FcmTokenRequest(
    @NotBlank String token
) {}
