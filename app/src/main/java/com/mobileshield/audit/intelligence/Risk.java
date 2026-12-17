package com.mobileshield.audit.intelligence;


import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** Pure, deterministic scoring. Unknown checks never count as passing. */
public final class Risk {
  public static int score(int passed, int failed) {
    if (passed + failed == 0) return -1;
    return Math.round(100f * passed / (passed + failed));
  }

  public static String level(int points) {
    return points >= 8 ? "High" : points >= 4 ? "Medium" : "Low";
  }

  public static List<String> urlFlags(String input) {
    List<String> issues = new ArrayList<>();
    try {
      URI u = new URI(input.trim());
      String scheme = u.getScheme();
      String host = u.getHost();
      if (host == null || (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme))) {
        issues.add("Enter a complete HTTP or HTTPS URL; no lookup performed.");
        return issues;
      }
      if (!"https".equalsIgnoreCase(scheme)) issues.add("Unencrypted HTTP");
      if (u.getUserInfo() != null) issues.add("URL contains misleading user-info");
      if (host.matches("[0-9.]+") || host.contains(":"))
        issues.add("IP address instead of a domain");
      if (host.toLowerCase(java.util.Locale.ROOT).contains("xn--"))
        issues.add("Internationalized domain: verify the displayed spelling");
      if (u.toString().length() > 150) issues.add("Unusually long URL");
    } catch (Exception e) {
      issues.add("Invalid URL; no lookup performed.");
    }
    return issues;
  }

  public static boolean validUrl(String input) {
    try {
      URI u = new URI(input.trim());
      return u.getHost() != null
          && ("https".equalsIgnoreCase(u.getScheme()) || "http".equalsIgnoreCase(u.getScheme()));
    } catch (Exception e) {
      return false;
    }
  }
}
