package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.check;

import com.mobileshield.audit.threat.Threat;

public class ThreatTest {
  public static void main(String[] args) throws Exception {
    check(Threat.parseResponse(200, "{}").contains("does not guarantee safety"), "no match");
    check(
        Threat.parseResponse(200, "{\"threat\":{\"threatTypes\":[\"MALWARE\"]}}")
            .contains("Threat list match"),
        "match");
    check(Threat.parseResponse(403, "{}").contains("No verdict"), "auth failure");
    check(Threat.parseResponse(200, "invalid").contains("no verdict"), "malformed response");
    check(
        Threat.parseResponse(200, "{\"threat\":{}}").contains("no verdict"), "missing threat list");
    check(
        Threat.lookup("file:///etc/passwd", "test").contains("Invalid"),
        "invalid URI rejected before network");
    check(
        Threat.lookup("https://example.org", "").contains("API key"),
        "blank key rejected before network");
    System.out.println("PASS: threat response parsing and pre-network validation (mock responses)");
  }
}
