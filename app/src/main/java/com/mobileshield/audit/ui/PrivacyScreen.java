package com.mobileshield.audit.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.provider.Settings;
import android.widget.LinearLayout;
import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.privacy.PermissionHistory;
import com.mobileshield.audit.reports.Report;
import com.mobileshield.audit.storage.Store;
import java.util.*;

final class PrivacyScreen extends Screen {
  PrivacyScreen(UiActivity host) {
    super(host);
  }

  @Override
  void show() {
    title("Privacy center", "Inspect granted permissions and review changes between scans.");
    if (!ensureScan()) return;
    LinearLayout c = card(body);
    text(c, "Permission inventory", 18, WHITE, true);
    Map<String, List<String>> map = PermissionHistory.inventory(host.result);
    String[] names = {
      "CAMERA",
      "RECORD_AUDIO",
      "ACCESS_FINE_LOCATION",
      "ACCESS_COARSE_LOCATION",
      "ACCESS_BACKGROUND_LOCATION",
      "READ_CONTACTS",
      "READ_SMS",
      "READ_CALL_LOG",
      "READ_CALENDAR",
      "READ_EXTERNAL_STORAGE",
      "READ_MEDIA_IMAGES",
      "READ_MEDIA_VIDEO",
      "POST_NOTIFICATIONS",
      "BLUETOOTH_CONNECT",
      "BODY_SENSORS"
    };
    for (String n : names) {
      String key = "android.permission." + n;
      List<String> list = map.getOrDefault(key, Collections.emptyList());
      button(
          c,
          n.replace('_', ' ') + "  ·  " + list.size(),
          () ->
              new AlertDialog.Builder(host)
                  .setTitle(n)
                  .setMessage(
                      list.isEmpty()
                          ? "No visible app reported this grant."
                          : String.join("\n", list))
                  .setPositiveButton("Close", null)
                  .show(),
          false);
    }
    LinearLayout changes = card(body);
    text(changes, "Permission change timeline", 18, WHITE, true);
    List<Audit.Result> history = Store.history(host);
    if (history.size() < 2)
      text(changes, "A second scan is needed for comparison.", 14, MUTED, false);
    else {
      List<String> updated = PermissionHistory.changes(history.get(0), history.get(1));
      text(
          changes,
          Report.date(history.get(1).time) + " → " + Report.date(history.get(0).time),
          12,
          MUTED,
          false);
      if (updated.isEmpty()) text(changes, "No observed changes.", 14, GREEN, false);
      else for (String s : updated) text(changes, s, 13, WHITE, false);
    }
    for (Audit.Finding f : host.result.findings) if (f.category.equals("Privacy")) finding(body, f);
    button(
        body,
        "Open Android privacy settings",
        () -> open(new Intent(Settings.ACTION_PRIVACY_SETTINGS)),
        false);
  }
}
