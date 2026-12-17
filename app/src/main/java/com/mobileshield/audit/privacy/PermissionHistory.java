package com.mobileshield.audit.privacy;

import com.mobileshield.audit.core.Audit;
import java.util.*;

public final class PermissionHistory {
  public static Map<String, List<String>> inventory(Audit.Result result) {
    Map<String, List<String>> map = new TreeMap<>();
    for (Audit.App a : result.apps)
      for (String p : a.grants)
        if (p.startsWith("android.permission."))
          map.computeIfAbsent(p, k -> new ArrayList<>()).add(a.name);
    return map;
  }

  public static List<String> changes(Audit.Result now, Audit.Result old) {
    List<String> out = new ArrayList<>();
    if (old == null) return out;
    Map<String, Audit.App> prev = new HashMap<>();
    for (Audit.App a : old.apps) prev.put(a.pkg, a);
    for (Audit.App a : now.apps) {
      Audit.App b = prev.remove(a.pkg);
      if (b == null) {
        out.add("Newly visible app: " + a.name);
        continue;
      }
      Set<String> before = new TreeSet<>(b.grants), after = new TreeSet<>(a.grants);
      for (String p : after) if (!before.contains(p)) out.add(a.name + " — newly granted " + p);
      for (String p : before)
        if (!after.contains(p)) out.add(a.name + " — no longer reported granted " + p);
    }
    for (Audit.App a : prev.values()) out.add("No longer visible: " + a.name);
    return out;
  }
}
