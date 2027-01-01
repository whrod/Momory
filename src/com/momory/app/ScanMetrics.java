package com.momory.app;
final class ScanMetrics {
 int gpsHits,gpsReads,aiHits,aiRuns,pending;
 long gpsMs,aiMs;
 String aiSummary(){return "AI 추론 "+aiRuns+"장 · 캐시 "+aiHits+"장";}
}
