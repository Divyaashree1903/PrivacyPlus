package com.mobileshield.audit.ui;

import android.content.Intent;
import android.widget.LinearLayout;
import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.reports.Report;
import com.mobileshield.audit.storage.Store;
import java.util.List;

final class ReportsScreen extends Screen {
  ReportsScreen(UiActivity host) {
    super(host);
  }

  @Override
  void show() {
    title("Scan reports", "Up to 10 snapshots stored privately on this device.");
    List<Audit.Result> past = Store.history(host);
    if (past.isEmpty()) {
      ensureScan();
      return;
    }
    for (Audit.Result r : past) {
      LinearLayout c = card(body);
      text(c, Report.date(r.time), 17, WHITE, true);
      text(
          c,
          "Score "
              + score(r.score(null))
              + "  •  "
              + r.apps.size()
              + " apps  •  "
              + r.count(Audit.WARN)
              + " review",
          14,
          MUTED,
          false);
      button(
          c,
          "View snapshot",
          () -> {
            host.result = r;
            host.tab = 0;
            render();
          },
          false);
      button(c, "Export Summary PDF", () -> export(r, true), true);
      button(c, "Export Detailed PDF", () -> export(r, false), false);
    }
  }

  private void export(Audit.Result r, boolean summary) {
    host.exportResult = r;
    Intent i =
        new Intent(Intent.ACTION_CREATE_DOCUMENT)
            .setType("application/pdf")
            .putExtra(Intent.EXTRA_TITLE,
                "PrivacyPlus-" + (summary ? "Summary-" : "Detailed-") + r.time + ".pdf");
    host.startActivityForResult(i, summary ? 102 : 100);
  }
}
