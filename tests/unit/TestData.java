package com.mobileshield.audit.tests;

import com.mobileshield.audit.core.Audit;

final class TestData {
  static void check(boolean condition, String message) {
    if (!condition) throw new AssertionError(message);
  }

  static Audit.App app(String pkg, String... grants) {
    Audit.App a = new Audit.App();
    a.pkg = pkg;
    a.name = pkg;
    a.version = "1";
    a.source = "Not reported";
    for (String grant : grants) {
      a.grants.add(grant);
      a.requested.add(grant);
    }
    return a;
  }

  static Audit.Finding finding(String cat, String status) {
    return new Audit.Finding(cat, cat + " sample", status, "Fixture observation", "Fixture action");
  }
}
