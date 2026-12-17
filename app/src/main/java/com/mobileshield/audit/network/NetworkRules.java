package com.mobileshield.audit.network;

import com.mobileshield.audit.core.Audit;

public final class NetworkRules {
  private NetworkRules() {}

  // Android security type identifiers: 0 open, 1 WEP, 2..6 recognized encrypted suites.
  // Other or future types are left unverified, not automatically passed.
  public static String wifiStatus(int type) {
    if (type == 0 || type == 1) return Audit.WARN;
    if (type >= 2 && type <= 6) return Audit.PASS;
    return Audit.UNKNOWN;
  }
}
