package com.mobileshield.audit.device;

import static com.mobileshield.audit.core.Audit.*;

import android.app.KeyguardManager;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import com.mobileshield.audit.core.*;
import java.io.File;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class DeviceScanner implements ScanModule {
  private final Context c;

  public DeviceScanner(Context context) {
    c = context;
  }

  @Override
  public String category() {
    return "Device";
  }

  @Override
  public void scan(ScanContext s) {
    String d = "Device";
    try {
      KeyguardManager k = c.getSystemService(KeyguardManager.class);
      s.check(
          d,
          "Secure screen lock",
          k.isDeviceSecure(),
          k.isDeviceSecure() ? "PIN, password or pattern configured." : "No secure lock detected.",
          "Set a secure screen lock.");
    } catch (Exception e) {
      s.unknown(d, "Secure screen lock");
    }
    for (String key : new String[] {"development_settings_enabled", "adb_enabled"}) {
      String label = key.equals("adb_enabled") ? "USB debugging" : "Developer options";
      try {
        int val = Settings.Global.getInt(c.getContentResolver(), key, -1);
        if (val < 0) s.unknown(d, label);
        else
          s.check(d, label, val == 0, val == 0 ? "Disabled" : "Enabled", "Turn off if not needed.");
      } catch (Exception e) {
        s.unknown(d, label);
      }
    }
    try {
      long days =
          ChronoUnit.DAYS.between(LocalDate.parse(Build.VERSION.SECURITY_PATCH), LocalDate.now());
      if (DeviceRules.patchStatus(days).equals(UNKNOWN)) s.unknown(d, "Security patch freshness");
      else
        s.check(
            d,
            "Security patch freshness",
            DeviceRules.patchStatus(days).equals(PASS),
            Build.VERSION.SECURITY_PATCH + " • " + days + " days old",
            "Install available system updates. 90 days is this app's review threshold.");
    } catch (Exception e) {
      s.unknown(d, "Security patch freshness");
    }
    s.add(
        d,
        "Android version",
        INFO,
        Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
        "Check your manufacturer's support policy.");
    try {
      DevicePolicyManager m = c.getSystemService(DevicePolicyManager.class);
      int encryption = m.getStorageEncryptionStatus();
      if (encryption == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE
          || encryption == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_PER_USER
          || encryption == DevicePolicyManager.ENCRYPTION_STATUS_ACTIVE_DEFAULT_KEY)
        s.check(d, "Device encryption", true, "Android reports active encryption.", "");
      else if (encryption == DevicePolicyManager.ENCRYPTION_STATUS_INACTIVE)
        s.check(
            d,
            "Device encryption",
            false,
            "Android reports inactive encryption.",
            "Enable device encryption if supported.");
      else s.unknown(d, "Device encryption");
    } catch (Exception e) {
      s.unknown(d, "Device encryption");
    }
    List<String> root = new ArrayList<>();
    for (String p : new String[] {"/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su"})
      if (new File(p).exists()) root.add(p);
    if (Build.TAGS != null && Build.TAGS.contains("test-keys")) root.add("Test build signing keys");
    s.add(
        d,
        "Root indicators",
        DeviceRules.rootStatus(root),
        root.isEmpty()
            ? "No checked indicators found; root status NOT verified."
            : String.join(", ", root),
        "Review device integrity; this app never requests or uses root.");
    s.unknown(d, "Bootloader lock");
    s.unknown(d, "Play Protect status");
    s.unknown(d, "User-installed certificates");
  }
}
