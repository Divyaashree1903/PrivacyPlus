package com.mobileshield.audit.monitoring;

public final class MonitoringPolicy {
  public static final long INTERVAL_MS = 6 * 60 * 60 * 1000L;

  public static boolean shouldAlert(int changes, int currentWarnings, int previousWarnings) {
    return changes > 0 || currentWarnings > previousWarnings;
  }
}
