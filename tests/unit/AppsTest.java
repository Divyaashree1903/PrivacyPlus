package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.*;

import com.mobileshield.audit.apps.AppRules;
import com.mobileshield.audit.core.Audit;

public class AppsTest {
  public static void main(String[] args) {
    Audit.App a = app("demo.a", "CAMERA", "MICROPHONE"), b = app("demo.b", "CAMERA");
    AppRules.evaluate(a, 2, false, false, false);
    check(a.risk == 2 && !AppRules.highPriority(a), "ordinary permission exposure");
    a.source = "example.installer";
    AppRules.evaluate(a, 9, true, true, true);
    check(a.risk == 16 && AppRules.highPriority(a), "capped grants and special access weights");
    AppRules.evaluate(a, 9, true, true, true);
    check(a.risk == 16 && a.reasons.size() == 5, "idempotent risk calculation");
    a.system = true;
    check(!AppRules.highPriority(a), "system apps excluded from third-party aggregate");
    check(
        AppRules.onlyGranted(a, b).size() == 1 && AppRules.onlyGranted(a, b).contains("MICROPHONE"),
        "app comparison");
    a.requested.add("android.permission.SYSTEM_ALERT_WINDOW");
    AppRules.evaluate(a, 0, false, false, false);
    check(
        a.reasons.stream().anyMatch(r -> r.contains("not verified")),
        "requested overlay is not a confirmed grant");
    System.out.println("PASS: app risk weights, idempotency, system classification and comparison");
  }
}
