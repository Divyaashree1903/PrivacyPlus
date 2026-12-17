package com.mobileshield.audit.hardware;

public final class HardwareRules {
  private HardwareRules() {}

  public static String availability(boolean reported) {
    return reported ? "Hardware reported available" : "Hardware not reported";
  }
}
