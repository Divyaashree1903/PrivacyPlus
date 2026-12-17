package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.*;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.reports.ReportContent;

public class ReportTest {
  public static void main(String[] args) {
    Audit.Result r = new Audit.Result();
    String empty = String.join("\n", ReportContent.lines(r));
    check(
        empty.contains("Not assessed") && empty.contains("VISIBLE APPLICATIONS (0)"),
        "empty report");
    r.findings.add(finding("Device", Audit.WARN));
    r.findings.add(finding("Privacy", Audit.UNKNOWN));
    r.apps.add(app("example.app", "android.permission.CAMERA"));
    String text = String.join("\n", ReportContent.lines(r));
    check(
        text.contains("0/100") && text.contains("1 review") && text.contains("1 unknown"),
        "scored report");
    check(
        text.contains("Fixture action")
            && text.contains("example.app")
            && text.contains("android.permission.CAMERA"),
        "real report content");
    check(text.contains("not a malware verdict"), "important limitation");
    String summary = String.join("\n", ReportContent.summaryLines(r));
    check(summary.contains("0/100") && summary.contains("1 review")
        && summary.contains("1 unknown") && summary.contains("Fixture action"), "summary findings");
    check(!summary.contains("android.permission.CAMERA"), "summary omits full permission inventory");
    Audit.Result many = new Audit.Result();
    many.findings.add(finding("Device", Audit.PASS));
    for (int i = 0; i < 407; i++) {
      Audit.App entry = app("app." + i, "android.permission.CAMERA");
      entry.risk = i < 15 ? 10 : 0;
      entry.system = i >= 200;
      many.apps.add(entry);
    }
    String compact = String.join("\n", ReportContent.summaryLines(many));
    String detailed = String.join("\n", ReportContent.lines(many));
    check(compact.contains("Visible apps: 407") && compact.contains("High review priority (user apps): 15")
        && compact.contains("5 more high-priority apps"), "summary count and cap");
    check(compact.length() < detailed.length() / 10, "compact output");
    check(detailed.contains("app.406") && detailed.contains("android.permission.CAMERA"),
        "detailed export still contains every app");
    System.out.println("PASS: summary and detailed PDF report content generation (rendering requires Android)");
  }
}
