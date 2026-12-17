package com.mobileshield.audit.device;

import com.mobileshield.audit.core.Audit;
import java.util.List;

public final class DeviceRules {
  private DeviceRules() {}

  public static String patchStatus(long ageDays) {
    return ageDays < 0 ? Audit.UNKNOWN : ageDays <= 90 ? Audit.PASS : Audit.WARN;
  }

  public static String rootStatus(List<String> indicators) {
    return indicators.isEmpty() ? Audit.INFO : Audit.WARN;
  }
}
