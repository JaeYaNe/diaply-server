package com.reday.ai.service;

import com.reday.ai.dto.AiPersona;

public interface AiService {

  String generateReview(String diaryContent, AiPersona persona);
}
