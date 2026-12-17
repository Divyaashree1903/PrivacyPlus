package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.*;

import com.mobileshield.audit.apps.AppRules;
import com.mobileshield.audit.core.*;
import com.mobileshield.audit.dashboard.DashboardSummary;
import com.mobileshield.audit.device.DeviceRules;
import com.mobileshield.audit.hardware.HardwareRules;
import com.mobileshield.audit.monitoring.MonitoringPolicy;
import com.mobileshield.audit.network.NetworkRules;
import com.mobileshield.audit.privacy.PermissionHistory;
import com.mobileshield.audit.reports.ReportContent;
import com.mobileshield.audit.storage.HistoryCodec;
import java.util.*;
import java.util.function.Consumer;

/** Real orchestration & rules with simulated Android observations. No Android device claimed. */
public class ScanIntegrationTest {
  static ScanModule module(String category, Consumer<ScanContext> action) {
    return new ScanModule() {
      public String category() {
        return category;
      }

      public void scan(ScanContext s) {
        action.accept(s);
      }
    };
  }

  static ScanEngine engine(boolean warning) {
    return new ScanEngine(
        Arrays.asList(
            module(
                "Device",
                s ->
                    s.add(
                        "Device",
                        "Patch",
                        DeviceRules.patchStatus(warning ? 120 : 30),
                        "Patch fixture",
                        "Update")),
            module(
                "Privacy",
                s -> {
                  s.access.add("fixture.app");
                  s.accessKnown = true;
                  s.add("Privacy", "Live use", Audit.UNKNOWN, "Not available", "");
                }),
            module(
                "Network",
                s ->
                    s.add(
                        "Network",
                        "Wi-Fi",
                        NetworkRules.wifiStatus(warning ? 0 : 4),
                        "Network fixture",
                        "Trust encrypted Wi-Fi")),
            module(
                "Hardware",
                s -> s.add("Hardware", "Camera", Audit.INFO, HardwareRules.availability(true), "")),
            module(
                "Apps",
                s -> {
                  Audit.App a = app("fixture.app", "android.permission.CAMERA");
                  if (warning) {
                    a.grants.add("android.permission.RECORD_AUDIO");
                    a.requested.add("android.permission.RECORD_AUDIO");
                  }
                  AppRules.evaluate(a, warning ? 2 : 1, s.access.contains(a.pkg), false, false);
                  s.result.apps.add(a);
                  s.check(
                      "Apps",
                      "App priority",
                      !AppRules.highPriority(a),
                      "Fixture app review",
                      "Review grants");
                })));
  }

  public static void main(String[] args) throws Exception {
    ScanEngine firstEngine = engine(false);
    Audit.Result first = firstEngine.scan(),
        again = firstEngine.scan(),
        second = engine(true).scan();
    check(
        first.findings.size() == 5 && first.apps.size() == 1 && again.findings.size() == 5,
        "all scanner modules invoked; no state carryover");
    check(first.apps.get(0).risk == 4, "privacy signal flowed to app risk");
    check(first.score(null) == 100 && second.score(null) == 33, "integrated scoring");
    check(
        DashboardSummary.of(second, null).review == 2
            && DashboardSummary.of(second, null).unknown == 1,
        "dashboard aggregate");
    String encoded = HistoryCodec.encode(second, Arrays.asList(first));
    List<Audit.Result> restored = HistoryCodec.decode(encoded);
    check(restored.size() == 2 && restored.get(0).score(null) == 33, "scan persistence format");
    List<String> delta = PermissionHistory.changes(restored.get(0), restored.get(1));
    check(
        delta.size() == 1 && delta.get(0).contains("RECORD_AUDIO"),
        "permission changes after reload");
    check(
        MonitoringPolicy.shouldAlert(
            delta.size(), second.count(Audit.WARN), first.count(Audit.WARN)),
        "alert decision");
    check(
        String.join("\n", ReportContent.lines(restored.get(0))).contains("fixture.app"),
        "report generated from integrated stored scan");
    Audit.Result partial =
        new ScanEngine(
                Arrays.asList(
                    module(
                        "Device",
                        s -> {
                          throw new IllegalStateException("fixture failure");
                        }),
                    module("Network", s -> s.check("Network", "Wi-Fi", true, "test", ""))))
            .scan();
    check(
        partial.count(Audit.UNKNOWN) == 1 && partial.count(Audit.PASS) == 1,
        "one failed module must not stop later scans");
    System.out.println(
        "PASS: module orchestration, shared context, scoring, serialization, change detection,"
            + " dashboard, alert and report integration; failure isolation");
  }
}
