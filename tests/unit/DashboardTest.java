package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.*;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.dashboard.DashboardSummary;

public class DashboardTest {
  public static void main(String[] args) {
    check(DashboardSummary.of(null, null).score == -1, "fresh install not assessed");
    Audit.Result r = new Audit.Result();
    r.findings.add(finding("Device", Audit.PASS));
    r.findings.add(finding("Network", Audit.WARN));
    r.findings.add(finding("Device", Audit.UNKNOWN));
    r.findings.add(finding("Hardware", Audit.INFO));
    DashboardSummary all = DashboardSummary.of(r, null), device = DashboardSummary.of(r, "Device");
    check(
        all.score == 50 && all.passed == 1 && all.review == 1 && all.unknown == 1,
        "overall display totals");
    check(
        device.score == 100 && device.unknown == 1 && device.categoryLabel().contains("1 unknown"),
        "unknown excluded and displayed");
    check(DashboardSummary.of(r, "Hardware").score == -1, "info-only category not assessed");
    System.out.println("PASS: dashboard score, categories and no-data behavior");
  }
}
