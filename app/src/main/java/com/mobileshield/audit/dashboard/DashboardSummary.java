package com.mobileshield.audit.dashboard;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.intelligence.Risk;

public final class DashboardSummary {
  public final int score, passed, review, unknown;

  private DashboardSummary(int score, int passed, int review, int unknown) {
    this.score = score;
    this.passed = passed;
    this.review = review;
    this.unknown = unknown;
  }

  public static DashboardSummary of(Audit.Result r, String category) {
    if (r == null) return new DashboardSummary(-1, 0, 0, 0);
    int p = 0, w = 0, u = 0;
    for (Audit.Finding f : r.findings) {
      if (category != null && !category.equals(f.category)) continue;
      if (Audit.PASS.equals(f.status)) p++;
      else if (Audit.WARN.equals(f.status)) w++;
      else if (Audit.UNKNOWN.equals(f.status)) u++;
    }
    return new DashboardSummary(Risk.score(p, w), p, w, u);
  }

  public String categoryLabel() {
    String info =
        review > 0 ? review + " to review" : passed > 0 ? passed + " passed" : "No scored checks";
    return info + (unknown > 0 ? " • " + unknown + " unknown" : "");
  }
}
