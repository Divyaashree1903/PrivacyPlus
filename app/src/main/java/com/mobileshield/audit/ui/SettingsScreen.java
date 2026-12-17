package com.mobileshield.audit.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.*;
import com.mobileshield.audit.monitoring.ScanJob;
import com.mobileshield.audit.storage.Store;

final class SettingsScreen extends Screen {
  SettingsScreen(UiActivity host) {
    super(host);
  }

  @Override
  void show() {
    title("Settings", "Control appearance, scanning, alerts and stored information.");
    LinearLayout appearance = card(body);
    text(appearance, "Appearance", 18, WHITE, true);
    text(appearance, "Threat Ops • charcoal and amber", 14, MUTED, false);
    button(
        appearance,
        host.light ? "Dark mode" : "Light mode",
        () -> changeAppearance(!host.light),
        true);
    text(appearance, host.light ? "Current: Light mode" : "Current: Dark mode", 13, MUTED, false);
    LinearLayout c = card(body);
    Switch auto = new Switch(host);
    auto.setText("Automatic audit (~6 hours)");
    auto.setTextColor(WHITE);
    auto.setChecked(host.getPreferences(0).getBoolean("auto", false));
    c.addView(auto);
    auto.setOnCheckedChangeListener(
        (v, on) -> {
          if (ScanJob.configure(host, on)) {
            host.getPreferences(0).edit().putBoolean("auto", on).apply();
            if (on
                && Build.VERSION.SDK_INT >= 33
                && host.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED)
              host.requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, 91);
            toast(on ? "Background scan scheduled" : "Automatic scan disabled");
          } else {
            toast("Scheduling failed");
            auto.setChecked(false);
          }
        });
    text(
        c,
        "Android decides exact execution time. Alerts depend on notification permission. No"
            + " continuous monitoring.",
        13,
        MUTED,
        false);
    button(
        c,
        "Open device security settings",
        () -> open(new Intent(Settings.ACTION_SECURITY_SETTINGS)),
        false);
    button(
        c,
        "Clear local scan history",
        () ->
            new AlertDialog.Builder(host)
                .setTitle("Delete saved scans?")
                .setMessage("All local snapshots will be removed. Exported copies are unaffected.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton(
                    "Delete",
                    (d, w) -> {
                      Store.clear(host);
                      host.result = null;
                      render();
                    })
                .show(),
        false);
    LinearLayout notes = card(body);
    text(notes, "About Privacy Plus", 18, WHITE, true);
    text(notes, "Version 1.2 • Android 10+ • Local-first security audit.", 14, MUTED, false);
    text(
        notes,
        "No camera or audio recording, packet capture, root commands, or remote app inventory"
            + " uploads. Broad package visibility is used only for the on-device security"
            + " inventory. Root indicators are partial. Unknown means unverified.",
        14,
        WHITE,
        false);
    button(
        notes,
        "Privacy and app settings",
        () ->
            open(
                new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + host.getPackageName()))),
        false);
  }
}
