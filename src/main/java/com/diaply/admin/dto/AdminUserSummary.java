package com.diaply.admin.dto;

import java.time.LocalDate;

public record AdminUserSummary(
    String userId,
    String nickNm,
    String loginId,
    String serviceType,
    LocalDate registerDate
) {}
