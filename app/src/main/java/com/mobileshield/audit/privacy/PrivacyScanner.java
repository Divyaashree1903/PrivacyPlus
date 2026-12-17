package com.mobileshield.audit.privacy;

import static com.mobileshield.audit.core.Audit.*;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import com.mobileshield.audit.core.*;
import java.util.*;

public final class PrivacyScanner implements ScanModule {
  private final Context c;

  public PrivacyScanner(Context context) {
    c = context;
  }

  @Override
  public String category() {
    return "Privacy";
  }

  @Override
  public void scan(ScanContext s) {
    try {
      DevicePolicyManager m = c.getSystemService(DevicePolicyManager.class);
      List<ComponentName> list = m.getActiveAdmins();
      if (list != null) for (ComponentName n : list) s.admins.add(n.getPackageName());
      s.adminsKnown = true;
      s.add(
          "Privacy",
          "Device administrators",
          INFO,
          s.admins.size() + " reported: " + String.join(", ", s.admins),
          "Review unfamiliar administrators.");
    } catch (Exception e) {
      s.unknown("Privacy", "Device administrators");
    }
    try {
      AccessibilityManager am = c.getSystemService(AccessibilityManager.class);
      for (AccessibilityServiceInfo i :
          am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
        if (i.getResolveInfo() != null && i.getResolveInfo().serviceInfo != null)
          s.access.add(i.getResolveInfo().serviceInfo.packageName);
      }
      s.accessKnown = true;
      s.add(
          "Privacy",
          "Enabled accessibility services",
          INFO,
          s.access.size() + " reported: " + String.join(", ", s.access),
          "Review each enabled service; legitimate tools may need accessibility.");
    } catch (Exception e) {
      s.unknown("Privacy", "Accessibility services");
    }
    try {
      String enabled =
          Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
      if (enabled != null) {
        for (String v : enabled.split(":")) {
          ComponentName n = ComponentName.unflattenFromString(v);
          if (n != null) s.listeners.add(n.getPackageName());
        }
        s.listenersKnown = true;
      }
      if (s.listenersKnown)
        s.add(
            "Privacy",
            "Notification listeners",
            INFO,
            s.listeners.size() + " reported: " + String.join(", ", s.listeners),
            "Review services with notification access.");
      else s.unknown("Privacy", "Notification listeners");
    } catch (Exception e) {
      s.unknown("Privacy", "Notification listeners");
    }
    s.unknown("Privacy", "Other apps' live camera / microphone usage");
    s.unknown("Privacy", "Other apps' permission access history");
    s.add(
        "Privacy",
        "Scan data handling",
        PASS,
        "Results stay in private local storage; online tools require a separate action.",
        "");
  }
}
