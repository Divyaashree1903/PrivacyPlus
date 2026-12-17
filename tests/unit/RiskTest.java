package com.mobileshield.audit.tests;

import com.mobileshield.audit.intelligence.Risk;

public class RiskTest {
  public static void main(String[] args) {
    check(Risk.score(3, 1) == 75, "score");
    check(Risk.score(0, 0) == -1, "unknown");
    check(Risk.score(0, 4) == 0, "all failed");
    check(Risk.level(8).equals("High") && Risk.level(4).equals("Medium"), "thresholds");
    check(Risk.urlFlags("https://example.com").isEmpty(), "normal URL");
    check(Risk.urlFlags("http://127.0.0.1").size() == 2, "HTTP and IP");
    check(!Risk.validUrl("file:///etc/passwd"), "reject non-web scheme");
    check(!Risk.urlFlags("https://example.com@bad.example").isEmpty(), "userinfo");
    check(!Risk.validUrl("not a url"), "invalid");
    System.out.println("PASS: 9 risk and URL assertions");
  }

  private static void check(boolean b, String name) {
    if (!b) throw new AssertionError(name);
  }
}
