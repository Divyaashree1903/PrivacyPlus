package com.mobileshield.audit.apps;

import com.mobileshield.audit.core.Audit;
import java.util.*;

public final class AppRules {
  private AppRules() {}

  public static void evaluate(
      Audit.App a, int sensitive, boolean access, boolean admin, boolean listener) {
    a.risk = 0;
    a.reasons.clear();
    if (sensitive > 0) {
      a.risk += Math.min(6, sensitive);
      a.reasons.add(sensitive + " granted dangerous permissions (review in context).");
    }
    if (!a.system && !a.source.equals("com.android.vending") && !a.source.equals("Not reported")) {
      a.risk += 2;
      a.reasons.add("Installer is not Google Play; verify source.");
    }
    if (access) {
      a.risk += 3;
      a.reasons.add("Enabled accessibility service.");
    }
    if (admin) {
      a.risk += 3;
      a.reasons.add("Active device administrator.");
    }
    if (listener) {
      a.risk += 2;
      a.reasons.add("Notification listener reported enabled.");
    }
    for (String special :
        new String[] {
          "android.permission.SYSTEM_ALERT_WINDOW", "android.permission.REQUEST_INSTALL_PACKAGES"
        })
      if (a.requested.contains(special))
        a.reasons.add(
            special.substring(19) + " requested; actual special-access grant is not verified.");
  }

  public static boolean highPriority(Audit.App a) {
    return !a.system && a.risk >= 8;
  }

  public static List<String> onlyGranted(Audit.App a, Audit.App b) {
    Set<String> only = new TreeSet<>(a.grants);
    only.removeAll(b.grants);
    return new ArrayList<>(only);
  }
}
