package com.mobileshield.audit.ui;

import com.mobileshield.audit.core.Audit;

final class AuditScreen extends Screen {
  AuditScreen(UiActivity host) {
    super(host);
  }

  @Override
  void show() {
    title("Device audit", "Real Android-reported checks and practical recommendations.");
    if (!ensureScan()) return;
    if (!host.auditCategory.equals("All"))
      button(
          body,
          "Show all audit categories",
          () -> {
            host.auditCategory = "All";
            render();
          },
          false);
    for (String cat : new String[] {"Device", "Network", "Hardware", "Apps", "Privacy"}) {
      if (!host.auditCategory.equals("All") && !host.auditCategory.equals(cat)) continue;
      text(body, cat, 19, WHITE, true);
      for (Audit.Finding f : host.result.findings) if (cat.equals(f.category)) finding(body, f);
    }
  }
}
