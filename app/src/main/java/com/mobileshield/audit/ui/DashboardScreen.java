package com.mobileshield.audit.ui;

import android.graphics.*;
import android.view.*;
import android.widget.*;
import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.dashboard.DashboardSummary;
import com.mobileshield.audit.reports.Report;

final class DashboardScreen extends Screen {
  DashboardScreen(UiActivity host) {
    super(host);
  }

  @Override
  void show() {
    title("Security overview", "Review your device’s actual security checks.");
    LinearLayout hero = card(body);
    boolean compact =
        host.getResources().getConfiguration().screenWidthDp < 360
            || host.getResources().getConfiguration().fontScale > 1.25f;
    LinearLayout summary = new LinearLayout(host);
    summary.setOrientation(compact ? 1 : 0);
    summary.setGravity(Gravity.CENTER_VERTICAL);
    hero.addView(summary);
    DashboardSummary snapshot = DashboardSummary.of(host.result, null);
    int score = snapshot.score;
    ScoreRing ring = new ScoreRing(score);
    summary.addView(ring, new LinearLayout.LayoutParams(compact ? -1 : dp(132), dp(140)));
    LinearLayout details = new LinearLayout(host);
    details.setOrientation(1);
    details.setPadding(compact ? 0 : dp(12), 0, 0, 0);
    summary.addView(
        details,
        compact ? new LinearLayout.LayoutParams(-1, -2) : new LinearLayout.LayoutParams(0, -2, 1));
    text(details, "Security score", 18, WHITE, true);
    text(
        details,
        score < 0 ? "Not assessed" : score + "/100 assessed checks",
        15,
        palette.accentText,
        true);
    text(
        details,
        host.result == null ? "Run your first audit." : snapshot.review + " checks need review",
        13,
        MUTED,
        false);
    if (host.result != null) {
      LinearLayout metrics = new LinearLayout(host);
      metrics.setOrientation(0);
      hero.addView(metrics);
      metric(metrics, "Passed", snapshot.passed, GREEN);
      metric(metrics, "Review", snapshot.review, AMBER);
      metric(metrics, "Unknown", snapshot.unknown, GRAY);
    }
    text(
        hero,
        host.result == null
            ? "No data has been collected."
            : "Last scan: " + Report.date(host.result.time),
        13,
        MUTED,
        false);
    text(
        hero,
        "Score excludes unknown and informational checks; it is not a malware verdict.",
        12,
        MUTED,
        false);
    button(hero, host.scanning ? "Scanning…" : "Run full device scan", this::startScan, true);
    if (host.scanning) {
      ProgressBar progress = new ProgressBar(host, null, android.R.attr.progressBarStyleHorizontal);
      progress.setIndeterminate(true);
      hero.addView(progress, new LinearLayout.LayoutParams(-1, dp(6)));
    }
    String[] order = {"Device", "Apps", "Network", "Privacy", "Hardware"};
    for (String cat : order) categoryCard(cat);
    if (host.result != null && snapshot.review > 0) {
      LinearLayout c = card(body);
      text(c, "Recommended next actions", 18, AMBER, true);
      int n = 0;
      for (Audit.Finding f : host.result.findings)
        if (Audit.WARN.equals(f.status) && n++ < 3) text(c, "• " + f.fix, 14, WHITE, false);
    }
    LinearLayout shortcuts = card(body);
    text(shortcuts, "Security toolkit", 17, WHITE, true);
    button(
        shortcuts,
        "URL and QR review",
        () -> {
          host.tab = 4;
          render();
        },
        false);
    button(
        shortcuts,
        "Scan history and reports",
        () -> {
          host.tab = 5;
          render();
        },
        false);
  }

  private void metric(LinearLayout parent, String name, int count, int color) {
    LinearLayout m = new LinearLayout(host);
    m.setOrientation(1);
    m.setGravity(Gravity.CENTER);
    m.setPadding(dp(3), dp(9), dp(3), dp(9));
    m.setBackground(shape(palette.secondary, 8));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
    lp.setMargins(dp(2), dp(5), dp(2), dp(10));
    parent.addView(m, lp);
    TextView n = label(String.valueOf(count), 21, color, true);
    n.setGravity(Gravity.CENTER);
    m.addView(n);
    TextView l = label(name, 11, MUTED, false);
    l.setGravity(Gravity.CENTER);
    m.addView(l);
  }

  private void categoryCard(String cat) {
    LinearLayout row = new LinearLayout(host);
    row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(dp(13), dp(13), dp(13), dp(13));
    row.setBackground(touch(PANEL, 12));
    row.setMinimumHeight(dp(74));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.bottomMargin = dp(9);
    body.addView(row, lp);
    Glyph glyph = new Glyph(cat);
    glyph.setBackground(shape(palette.tile, 10));
    row.addView(glyph, new LinearLayout.LayoutParams(dp(43), dp(43)));
    LinearLayout copy = new LinearLayout(host);
    copy.setOrientation(1);
    copy.setPadding(dp(12), 0, dp(8), 0);
    row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
    String name =
        cat.equals("Device")
            ? "Device security"
            : cat.equals("Apps")
                ? "App permissions"
                : cat.equals("Network")
                    ? "Network security"
                    : cat.equals("Privacy") ? "Privacy checks" : "Hardware & sensors";
    text(copy, name, 16, WHITE, true);
    String info = "Not scanned";
    if (host.result != null) info = DashboardSummary.of(host.result, cat).categoryLabel();
    text(copy, info, 13, MUTED, false);
    TextView arrow = label("›", 24, palette.accentText, true);
    row.addView(arrow);
    row.setContentDescription(name + ". " + info);
    row.setOnClickListener(
        v -> {
          host.auditCategory = cat;
          host.tab = cat.equals("Apps") ? 2 : cat.equals("Privacy") ? 3 : 1;
          render();
        });
  }

  /** Small vector-style category icons rendered without image dependencies. */
  private final class Glyph extends View {
    final String type;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    Glyph(String type) {
      super(host);
      this.type = type;
      setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onDraw(Canvas c) {
      super.onDraw(c);
      c.save();
      c.translate(getWidth() / 2f, getHeight() / 2f);
      float scale = dp(23) / 24f;
      c.scale(scale, scale);
      p.setColor(palette.accentText);
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(2);
      p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeJoin(Paint.Join.ROUND);
      if (type.equals("Device")) {
        Path path = new Path();
        path.moveTo(0, -10);
        path.lineTo(9, -6);
        path.lineTo(8, 1);
        path.quadTo(6, 8, 0, 11);
        path.quadTo(-6, 8, -8, 1);
        path.lineTo(-9, -6);
        path.close();
        c.drawPath(path, p);
        c.drawLine(-4, 0, -1, 3, p);
        c.drawLine(-1, 3, 4, -3, p);
      } else if (type.equals("Apps")) {
        for (int x : new int[] {-10, 2})
          for (int y : new int[] {-10, 2}) c.drawRoundRect(x, y, x + 8, y + 8, 1.5f, 1.5f, p);
      } else if (type.equals("Network")) {
        c.drawArc(-13, -8, 13, 18, 225, 90, false, p);
        c.drawArc(-9, -3, 9, 15, 225, 90, false, p);
        c.drawArc(-5, 2, 5, 12, 225, 90, false, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(0, 9, 1.5f, p);
      } else if (type.equals("Privacy")) {
        c.drawRoundRect(-8, -1, 8, 10, 2, 2, p);
        c.drawArc(-5, -11, 5, 0, 180, 180, false, p);
        c.drawLine(-5, -5, -5, -1, p);
        c.drawLine(5, -5, 5, -1, p);
        c.drawLine(0, 3, 0, 6, p);
      } else {
        c.drawRoundRect(-7, -7, 7, 7, 2, 2, p);
        for (int k : new int[] {-4, 0, 4}) {
          c.drawLine(k, -10, k, -7, p);
          c.drawLine(k, 7, k, 10, p);
          c.drawLine(-10, k, -7, k, p);
          c.drawLine(7, k, 10, k, p);
        }
      }
      c.restore();
    }
  }

  private final class ScoreRing extends View {
    final int score;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    ScoreRing(int score) {
      super(host);
      this.score = score;
      setContentDescription(
          score < 0 ? "Security score not assessed" : "Security score " + score + " out of 100");
    }

    @Override
    protected void onDraw(Canvas cv) {
      super.onDraw(cv);
      float x = getWidth() / 2f, y = getHeight() / 2f, r = Math.min(x, y) - dp(11);
      if (r <= 0) return;
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(dp(9));
      p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(palette.track);
      cv.drawCircle(x, y, r, p);
      if (score >= 0) {
        p.setColor(palette.accent);
        cv.drawArc(x - r, y - r, x + r, y + r, -90, score * 3.6f, false, p);
      }
      p.setStyle(Paint.Style.FILL);
      p.setColor(WHITE);
      p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextAlign(Paint.Align.CENTER);
      p.setTextSize(dp(36));
      cv.drawText(host.score(score), x, y + dp(5), p);
      p.setColor(MUTED);
      p.setTextSize(dp(11));
      cv.drawText("/ 100", x, y + dp(24), p);
    }
  }
}
