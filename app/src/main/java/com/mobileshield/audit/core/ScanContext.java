package com.mobileshield.audit.core;

import java.util.*;

public final class ScanContext {
  public final Audit.Result result = new Audit.Result();
  public final Set<String> access = new HashSet<>(),
      admins = new HashSet<>(),
      listeners = new HashSet<>();
  public boolean accessKnown, adminsKnown, listenersKnown;

  public void add(String cat, String title, String status, String detail, String fix) {
    result.findings.add(new Audit.Finding(cat, title, status, detail, fix));
  }

  public void check(String cat, String title, boolean good, String detail, String fix) {
    add(cat, title, good ? Audit.PASS : Audit.WARN, detail, fix);
  }

  public void unknown(String cat, String title) {
    add(
        cat,
        title,
        Audit.UNKNOWN,
        "Android did not expose a reliable result.",
        "Verify in Android Settings.");
  }
}
