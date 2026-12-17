package com.mobileshield.audit.reports;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.intelligence.Risk;
import java.text.DateFormat;
import java.util.*;

public final class ReportContent {
  public static String date(long time) {
    return DateFormat.getDateTimeInstance().format(new Date(time));
  }

  /** Concise report; the detailed export remains available with every permission. */
  public static List<String> summaryLines(Audit.Result r) {
    List<String> lines = new ArrayList<>();
    lines.add("Scan: " + date(r.time));
    int score = r.score(null);
    lines.add("Security score: " + (score < 0 ? "Not assessed" : score + "/100"));
    lines.add("Passed: " + r.count(Audit.PASS) + " | Review: " + r.count(Audit.WARN)
        + " | Unknown: " + r.count(Audit.UNKNOWN));
    lines.add("Unknown and informational checks are excluded from the score. This is not a malware verdict.");
    lines.add("");
    lines.add("SECURITY CATEGORY OVERVIEW");
    for (String category : Audit.CATEGORIES) {
      int pass = 0, review = 0, unknown = 0;
      for (Audit.Finding finding : r.findings) {
        if (!category.equals(finding.category)) continue;
        if (Audit.PASS.equals(finding.status)) pass++;
        if (Audit.WARN.equals(finding.status)) review++;
        if (Audit.UNKNOWN.equals(finding.status)) unknown++;
      }
      lines.add(category + ": " + pass + " passed, " + review + " review, "
          + unknown + " unknown");
    }
    lines.add("");
    lines.add("FINDINGS REQUIRING REVIEW");
    if (r.count(Audit.WARN) == 0) lines.add("No review findings reported.");
    for (Audit.Finding f : r.findings) {
      if (!Audit.WARN.equals(f.status)) continue;
      lines.add(f.category + " / " + f.title);
      lines.add(f.detail);
      if (!f.fix.isEmpty()) lines.add("Action: " + f.fix);
    }
    lines.add("");
    lines.add("UNVERIFIED CHECKS");
    if (r.count(Audit.UNKNOWN) == 0) lines.add("No unknown findings reported.");
    for (Audit.Finding f : r.findings) {
      if (Audit.UNKNOWN.equals(f.status)) lines.add(f.category + " / " + f.title);
    }
    lines.add("");
    lines.add("APPLICATION RISK OVERVIEW");
    int system = 0;
    List<Audit.App> high = new ArrayList<>();
    for (Audit.App a : r.apps) {
      if (a.system) system++;
      else if (a.risk >= 8) high.add(a);
    }
    high.sort(Comparator.comparingInt((Audit.App a) -> a.risk).reversed()
        .thenComparing(a -> a.pkg));
    lines.add("Visible apps: " + r.apps.size() + " | System: " + system
        + " | User: " + (r.apps.size() - system));
    lines.add("High review priority (user apps): " + high.size());
    int shown = Math.min(10, high.size());
    for (int i = 0; i < shown; i++) {
      Audit.App a = high.get(i);
      lines.add(a.name + " (" + a.pkg + ") - " + a.risk + " points");
    }
    if (high.size() > shown) lines.add((high.size() - shown) + " more high-priority apps in detailed report.");
    lines.add("Review priority is not evidence of malware.");
    lines.add("For complete app permissions and all findings, export the detailed report.");
    return lines;
  }

  public static List<String> lines(Audit.Result r) {
    List<String> lines = new ArrayList<>();
    lines.add("Scan: " + date(r.time));
    lines.add(
        "Score: "
            + (r.score(null) < 0 ? "Not assessed" : r.score(null) + "/100")
            + " • "
            + r.count(Audit.WARN)
            + " review • "
            + r.count(Audit.UNKNOWN)
            + " unknown");
    lines.add(
        "Score = passed / (passed + review) * 100. Unknown and informational checks excluded. This"
            + " is not a malware verdict.");
    for (Audit.Finding f : r.findings) {
      lines.add("[" + f.status + "] " + f.category + " / " + f.title);
      lines.add(f.detail);
      if (!f.fix.isEmpty()) lines.add("Action: " + f.fix);
    }
    lines.add("VISIBLE APPLICATIONS (" + r.apps.size() + ")");
    for (Audit.App a : r.apps) {
      lines.add(a.name + " — " + a.pkg + " | " + Risk.level(a.risk) + " review priority");
      lines.add("Version: " + a.version + " | Installer: " + a.source);
      if (!a.reasons.isEmpty()) lines.add("Indicators: " + String.join("; ", a.reasons));
      lines.add("Granted: " + String.join(", ", a.grants));
      lines.add("Requested: " + String.join(", ", a.requested));
    }
    return lines;
  }
}
