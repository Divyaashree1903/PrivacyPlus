package com.mobileshield.audit.apps;

import static com.mobileshield.audit.core.Audit.*;

import android.content.Context;
import android.content.pm.*;
import android.os.Build;
import com.mobileshield.audit.core.*;
import java.util.*;

public final class AppsScanner implements ScanModule {
  private final Context c;
  private final PackageManager pm;

  public AppsScanner(Context context) {
    c = context;
    pm = context.getPackageManager();
  }

  @Override
  public String category() {
    return "Apps";
  }

  @Override
  public void scan(ScanContext s) {
    int high = 0, errors = 0;
    List<PackageInfo> packages;
    try {
      packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
    } catch (Exception e) {
      s.unknown("Apps", "Installed application inventory");
      return;
    }
    for (PackageInfo p : packages) {
      try {
        if (p.applicationInfo == null) continue;
        App a = new App();
        a.pkg = p.packageName;
        a.name = String.valueOf(pm.getApplicationLabel(p.applicationInfo));
        a.version = p.versionName == null ? "Unknown" : p.versionName;
        a.system = (p.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
        try {
          String installer =
              Build.VERSION.SDK_INT >= 30
                  ? pm.getInstallSourceInfo(a.pkg).getInstallingPackageName()
                  : pm.getInstallerPackageName(a.pkg);
          a.source = installer == null ? "Not reported" : installer;
        } catch (Exception e) {
          a.source = "Not reported";
        }
        int sensitive = 0;
        if (p.requestedPermissions != null)
          for (int i = 0; i < p.requestedPermissions.length; i++) {
            String permission = p.requestedPermissions[i];
            a.requested.add(permission);
            boolean granted =
                p.requestedPermissionsFlags != null
                    && i < p.requestedPermissionsFlags.length
                    && (p.requestedPermissionsFlags[i] & PackageInfo.REQUESTED_PERMISSION_GRANTED)
                        != 0;
            if (granted) {
              a.grants.add(permission);
              try {
                PermissionInfo pi = pm.getPermissionInfo(permission, 0);
                if (pi.getProtection() == PermissionInfo.PROTECTION_DANGEROUS) sensitive++;
              } catch (Exception ignored) {
              }
            }
          }
        AppRules.evaluate(
            a,
            sensitive,
            s.access.contains(a.pkg),
            s.admins.contains(a.pkg),
            s.listeners.contains(a.pkg));
        if (AppRules.highPriority(a)) high++;
        s.result.apps.add(a);
      } catch (Exception e) {
        errors++;
      }
    }
    s.result.apps.sort(
        Comparator.comparingInt((App a) -> a.risk)
            .reversed()
            .thenComparing(a -> a.name.toLowerCase(Locale.ROOT)));
    s.add(
        "Apps",
        "Visible application inventory",
        INFO,
        s.result.apps.size()
            + " visible apps; "
            + errors
            + " unreadable. Work profiles and OS visibility may limit results.",
        "");
    if (s.result.apps.isEmpty()) s.unknown("Apps", "Third-party app review indicators");
    else if (errors > 0)
      s.add(
          "Apps",
          "Third-party app review indicators",
          UNKNOWN,
          high + " high-priority review candidates among readable apps; inventory incomplete.",
          "Review manually.");
    else
      s.add(
          "Apps",
          "Third-party app review indicators",
          high == 0 ? PASS : WARN,
          high + " non-system apps have high review priority; this is not malware detection.",
          "Review permissions, source and special access in App details.");
    if (!s.accessKnown || !s.adminsKnown || !s.listenersKnown)
      s.unknown("Apps", "Complete special access inventory");
  }
}
