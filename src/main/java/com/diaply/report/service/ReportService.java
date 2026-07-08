package com.diaply.report.service;

import com.diaply.report.dto.ReportRequest;

public interface ReportService {
  void create(String reporterId, ReportRequest request);
}
