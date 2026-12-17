package com.mobileshield.audit.core;

import java.util.*;

/** Ordered, isolated scanner composition. A failed module cannot block later modules. */
public final class ScanEngine {
  private final List<ScanModule> modules;

  public ScanEngine(List<ScanModule> modules) {
    this.modules = new ArrayList<>(modules);
  }

  public Audit.Result scan() {
    ScanContext s = new ScanContext();
    for (ScanModule m : modules) {
      try {
        m.scan(s);
      } catch (RuntimeException e) {
        s.unknown(m.category(), "Module incomplete");
      }
    }
    return s.result;
  }
}
