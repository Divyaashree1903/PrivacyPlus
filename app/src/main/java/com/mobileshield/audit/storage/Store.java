package com.mobileshield.audit.storage;

import android.content.Context;
import android.util.AtomicFile;
import com.mobileshield.audit.core.Audit;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

public final class Store {
  private final AtomicFile file;

  Store(Context c) {
    file = new AtomicFile(new File(c.getFilesDir(), "scans.json"));
  }

  public static synchronized List<Audit.Result> history(Context c) {
    List<Audit.Result> out = new ArrayList<>();
    try {
      out = HistoryCodec.decode(new String(new Store(c).file.readFully(), StandardCharsets.UTF_8));
    } catch (FileNotFoundException ignored) {
    } catch (Exception e) {
      android.util.Log.w("MobileShield", "Cannot open saved scans", e);
    }
    return out;
  }

  public static synchronized void save(Context c, Audit.Result r) throws Exception {
    List<Audit.Result> old = history(c);
    String encoded = HistoryCodec.encode(r, old);
    AtomicFile f = new Store(c).file;
    FileOutputStream stream = f.startWrite();
    try {
      stream.write(encoded.getBytes(StandardCharsets.UTF_8));
      f.finishWrite(stream);
    } catch (Exception e) {
      f.failWrite(stream);
      throw e;
    }
  }

  public static synchronized void clear(Context c) {
    new Store(c).file.delete();
  }
}
