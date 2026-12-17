package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.*;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.storage.HistoryCodec;
import java.util.*;

public class StorageTest {
  public static void main(String[] args) throws Exception {
    Audit.Result r = new Audit.Result();
    r.time = 1234;
    r.findings.add(finding("Device", Audit.WARN));
    r.apps.add(app("demo.app", "android.permission.CAMERA"));
    List<Audit.Result> past = new ArrayList<>();
    for (int i = 0; i < 15; i++) past.add(new Audit.Result());
    List<Audit.Result> data = HistoryCodec.decode(HistoryCodec.encode(r, past));
    check(data.size() == 10 && data.get(0).time == 1234, "latest first, retention limited");
    check(data.get(0).findings.get(0).status.equals(Audit.WARN), "finding roundtrip");
    check(
        data.get(0).apps.get(0).grants.contains("android.permission.CAMERA"),
        "permission roundtrip");
    check(HistoryCodec.decode("[]").isEmpty(), "empty history");
    boolean rejected = false;
    try {
      HistoryCodec.decode("invalid");
    } catch (Exception e) {
      rejected = true;
    }
    check(rejected, "invalid JSON rejected");
    System.out.println("PASS: JSON snapshot roundtrip, history retention, and malformed input");
  }
}
