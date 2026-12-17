package com.mobileshield.audit.storage;

import com.mobileshield.audit.core.Audit;
import java.util.*;
import org.json.*;

public final class HistoryCodec {
  private static final int LIMIT = 10;

  public static String encode(Audit.Result latest, List<Audit.Result> older) throws JSONException {
    JSONArray a = new JSONArray();
    a.put(latest.json());
    for (int i = 0; i < Math.min(LIMIT - 1, older.size()); i++) a.put(older.get(i).json());
    return a.toString();
  }

  public static List<Audit.Result> decode(String json) throws JSONException {
    JSONArray array = new JSONArray(json);
    List<Audit.Result> out = new ArrayList<>();
    for (int i = 0; i < array.length(); i++) out.add(Audit.Result.from(array.getJSONObject(i)));
    return out;
  }
}
