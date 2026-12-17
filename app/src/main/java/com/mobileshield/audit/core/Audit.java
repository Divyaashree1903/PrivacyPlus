package com.mobileshield.audit.core;

import com.mobileshield.audit.intelligence.Risk;
import java.util.*;
import org.json.*;

public final class Audit {
  public static final String PASS = "PASS", WARN = "REVIEW", UNKNOWN = "UNKNOWN", INFO = "INFO";
  public static final String[] CATEGORIES = {"Device", "Apps", "Privacy", "Network", "Hardware"};

  public static final class Finding {
    public String category, title, status, detail, fix;

    public Finding(String c, String t, String s, String d, String f) {
      category = c;
      title = t;
      status = s;
      detail = d;
      fix = f;
    }

    JSONObject json() throws JSONException {
      return new JSONObject()
          .put("category", category)
          .put("title", title)
          .put("status", status)
          .put("detail", detail)
          .put("fix", fix);
    }
  }

  public static final class App {
    public String name, pkg, version, source;
    public boolean system;
    public int risk;
    public final List<String> grants = new ArrayList<>(),
        requested = new ArrayList<>(),
        reasons = new ArrayList<>();

    JSONObject json() throws JSONException {
      return new JSONObject()
          .put("name", name)
          .put("pkg", pkg)
          .put("version", version)
          .put("source", source)
          .put("system", system)
          .put("risk", risk)
          .put("grants", new JSONArray(grants))
          .put("requested", new JSONArray(requested))
          .put("reasons", new JSONArray(reasons));
    }
  }

  public static final class Result {
    public long time = System.currentTimeMillis();
    public final List<Finding> findings = new ArrayList<>();
    public final List<App> apps = new ArrayList<>();

    public int score(String category) {
      int p = 0, w = 0;
      for (Finding f : findings) {
        if (category != null && !category.equals(f.category)) continue;
        if (PASS.equals(f.status)) p++;
        if (WARN.equals(f.status)) w++;
      }
      return Risk.score(p, w);
    }

    public int count(String status) {
      int n = 0;
      for (Finding f : findings) if (status.equals(f.status)) n++;
      return n;
    }

    public JSONObject json() throws JSONException {
      JSONArray fs = new JSONArray(), as = new JSONArray();
      for (Finding f : findings) fs.put(f.json());
      for (App a : apps) as.put(a.json());
      return new JSONObject().put("time", time).put("findings", fs).put("apps", as);
    }

    public static Result from(JSONObject o) throws JSONException {
      Result r = new Result();
      r.time = o.getLong("time");
      JSONArray fs = o.getJSONArray("findings");
      for (int i = 0; i < fs.length(); i++) {
        JSONObject f = fs.getJSONObject(i);
        r.findings.add(
            new Finding(
                f.getString("category"),
                f.getString("title"),
                f.getString("status"),
                f.getString("detail"),
                f.getString("fix")));
      }
      JSONArray as = o.getJSONArray("apps");
      for (int i = 0; i < as.length(); i++) {
        JSONObject a = as.getJSONObject(i);
        App x = new App();
        x.name = a.getString("name");
        x.pkg = a.getString("pkg");
        x.version = a.getString("version");
        x.source = a.getString("source");
        x.system = a.getBoolean("system");
        x.risk = a.getInt("risk");
        read(a.getJSONArray("grants"), x.grants);
        read(a.getJSONArray("requested"), x.requested);
        read(a.getJSONArray("reasons"), x.reasons);
        r.apps.add(x);
      }
      return r;
    }

    private static void read(JSONArray a, List<String> l) throws JSONException {
      for (int i = 0; i < a.length(); i++) l.add(a.getString(i));
    }
  }
}
