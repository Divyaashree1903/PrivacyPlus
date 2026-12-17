package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.check;

import com.mobileshield.audit.monitoring.MonitoringPolicy;

public class MonitoringTest {
  public static void main(String[] args) {
    check(MonitoringPolicy.INTERVAL_MS == 21600000L, "6 hour interval");
    check(MonitoringPolicy.shouldAlert(1, 0, 0), "permission change");
    check(MonitoringPolicy.shouldAlert(0, 2, 1), "increased warnings");
    check(!MonitoringPolicy.shouldAlert(0, 1, 1), "no changes");
    check(!MonitoringPolicy.shouldAlert(0, 0, 1), "decreased warnings");
    System.out.println("PASS: schedule interval and alert decision logic");
  }
}
