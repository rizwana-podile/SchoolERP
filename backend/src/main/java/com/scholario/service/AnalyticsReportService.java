package com.scholario.service;

import com.scholario.dto.ScholarioDtos.DashboardSummary;

public interface AnalyticsReportService {
    DashboardSummary dashboardSummary(Long schoolId);
    byte[] exportReport(String type, String format);
}
