package com.mobileshield.audit.tests;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.privacy.PermissionHistory;
import java.util.List;

public class ChangeTest {
  private static Audit.App app(String pkg, String... grants) {
    Audit.App a = new Audit.App();
    a.pkg = pkg;
    a.name = pkg;
    for (String p : grants) a.grants.add(p);
    return a;
  }

  public static void main(String[] args) {
    Audit.Result a = new Audit.Result(), b = new Audit.Result();
    a.apps.add(app("app.one", "camera"));
    a.apps.add(app("app.old", "sms"));
    b.apps.add(app("app.one", "microphone"));
    b.apps.add(app("app.new", "camera"));
    List<String> diff = PermissionHistory.changes(b, a);
    if (diff.size() != 4
        || diff.stream().noneMatch(s -> s.contains("newly granted microphone"))
        || diff.stream().noneMatch(s -> s.contains("no longer reported granted camera")))
      throw new AssertionError("change detection");
    if (!PermissionHistory.changes(a, a).isEmpty()) throw new AssertionError("identical scan");
    System.out.println("PASS: permission grants, revocations and visibility changes");
  }
}
