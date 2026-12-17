package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.*;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.privacy.PermissionHistory;
import java.util.*;

public class PrivacyTest {
  public static void main(String[] args) {
    Audit.Result r = new Audit.Result();
    r.apps.add(app("demo.one", "android.permission.CAMERA", "custom.permission.X"));
    r.apps.add(app("demo.two", "android.permission.CAMERA", "android.permission.RECORD_AUDIO"));
    Map<String, List<String>> inventory = PermissionHistory.inventory(r);
    check(inventory.get("android.permission.CAMERA").size() == 2, "camera list");
    check(
        inventory.get("android.permission.RECORD_AUDIO").equals(Arrays.asList("demo.two")),
        "microphone list");
    check(!inventory.containsKey("custom.permission.X"), "Android permission filter");
    check(PermissionHistory.changes(r, null).isEmpty(), "first scan has no change baseline");
    System.out.println("PASS: permission inventory and first-scan behavior");
  }
}
