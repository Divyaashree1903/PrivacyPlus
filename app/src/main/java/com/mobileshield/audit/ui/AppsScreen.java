package com.mobileshield.audit.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import com.mobileshield.audit.apps.AppRules;
import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.intelligence.*;
import java.util.*;

final class AppsScreen extends Screen {
  AppsScreen(UiActivity host) {
    super(host);
  }

  @Override
  void show() {
    title(
        "App intelligence",
        "Review permissions and installation indicators, not malware verdicts.");
    if (!ensureScan()) return;
    LinearLayout controls = card(body);
    text(controls, host.result.apps.size() + " visible applications", 15, WHITE, true);
    EditText field = new EditText(host);
    field.setSingleLine(true);
    field.setHint("Search by app or package");
    field.setText(host.search);
    field.setTextColor(WHITE);
    field.setHintTextColor(MUTED);
    controls.addView(field);
    Spinner filter = new Spinner(host);
    String[] options = {"All apps", "User apps", "High priority", "System apps"};
    filter.setAdapter(
        new ArrayAdapter<>(host, android.R.layout.simple_spinner_dropdown_item, options));
    filter.setSelection(Arrays.asList(options).indexOf(host.appFilter));
    controls.addView(filter);
    button(
        controls,
        "Apply filter",
        () -> {
          host.search = field.getText().toString();
          host.appFilter = String.valueOf(filter.getSelectedItem());
          render();
        },
        true);
    button(controls, "Compare two apps", this::compare, false);
    int count = 0;
    for (Audit.App a : host.result.apps) {
      if (host.appFilter.equals("User apps") && a.system
          || host.appFilter.equals("System apps") && !a.system
          || host.appFilter.equals("High priority") && a.risk < 8) continue;
      if (!(a.name + " " + a.pkg)
          .toLowerCase(Locale.ROOT)
          .contains(host.search.toLowerCase(Locale.ROOT))) continue;
      count++;
      LinearLayout c = card(body);
      text(c, a.name, 17, WHITE, true);
      text(c, a.pkg, 12, MUTED, false);
      text(
          c,
          Risk.level(a.risk)
              + " review  •  "
              + a.grants.size()
              + " granted  •  "
              + (a.system ? "System" : "User"),
          13,
          a.risk >= 8 ? AMBER : GREEN,
          true);
      c.setOnClickListener(v -> appDetail(a));
    }
    if (count == 0) text(body, "No applications match this filter.", 14, MUTED, false);
  }

  private void appDetail(Audit.App a) {
    LinearLayout content = new LinearLayout(host);
    content.setOrientation(1);
    content.setPadding(dp(16), dp(10), dp(16), dp(10));
    ScrollView sv = new ScrollView(host);
    sv.addView(content);
    text(content, a.pkg + "\nVersion " + a.version + "\nInstaller: " + a.source, 14, MUTED, false);
    text(
        content,
        "Rule-based priority: " + Risk.level(a.risk) + " (" + a.risk + " points)",
        17,
        AMBER,
        true);
    for (String reason : a.reasons) text(content, "• " + reason, 14, WHITE, false);
    boolean special = false;
    for (String s : a.reasons)
      if (s.contains("Enabled") || s.contains("Active device") || s.contains("reported enabled"))
        special = true;
    double model =
        OfflineModel.evaluate(
            a.grants.size(),
            special,
            !a.source.equals("com.android.vending") && !a.source.equals("Not reported"));
    text(
        content,
        "Experimental ML triage: " + (model >= .5 ? "Review suggested" : "Lower model priority"),
        15,
        GREEN,
        true);
    text(
        content,
        "Trained on illustrative cases, not validated malware data. Does not affect audit score.",
        12,
        MUTED,
        false);
    text(content, "Requested / reported grants", 16, WHITE, true);
    for (String p : a.requested)
      text(
          content,
          (a.grants.contains(p) ? "GRANTED  " : "NOT GRANTED / UNKNOWN  ") + p,
          12,
          MUTED,
          false);
    new AlertDialog.Builder(host)
        .setTitle(a.name)
        .setView(sv)
        .setNeutralButton(
            "App settings",
            (d, w) ->
                open(
                    new Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + a.pkg))))
        .setPositiveButton("Close", null)
        .show();
  }

  private void compare() {
    if (host.result.apps.size() < 2) {
      toast("At least two apps required");
      return;
    }
    final List<Audit.App> all = host.result.apps;
    String[] names = new String[all.size()];
    for (int i = 0; i < names.length; i++) names[i] = all.get(i).name + " • " + all.get(i).pkg;
    LinearLayout c = new LinearLayout(host);
    c.setOrientation(1);
    c.setPadding(dp(16), dp(8), dp(16), dp(8));
    Spinner a = new Spinner(host), b = new Spinner(host);
    a.setAdapter(new ArrayAdapter<>(host, android.R.layout.simple_spinner_dropdown_item, names));
    b.setAdapter(new ArrayAdapter<>(host, android.R.layout.simple_spinner_dropdown_item, names));
    b.setSelection(1);
    c.addView(a);
    c.addView(b);
    new AlertDialog.Builder(host)
        .setTitle("Compare granted permissions")
        .setView(c)
        .setPositiveButton(
            "Compare",
            (d, w) -> {
              Audit.App first = all.get(a.getSelectedItemPosition()),
                  second = all.get(b.getSelectedItemPosition());
              List<String> onlyA = AppRules.onlyGranted(first, second),
                  onlyB = AppRules.onlyGranted(second, first);
              new AlertDialog.Builder(host)
                  .setTitle("Permission comparison")
                  .setMessage(
                      first.name
                          + " only:\n"
                          + String.join("\n", onlyA)
                          + "\n\n"
                          + second.name
                          + " only:\n"
                          + String.join("\n", onlyB))
                  .setPositiveButton("Close", null)
                  .show();
            })
        .setNegativeButton("Cancel", null)
        .show();
  }
}
