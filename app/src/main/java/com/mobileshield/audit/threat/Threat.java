package com.mobileshield.audit.threat;

import com.mobileshield.audit.intelligence.Risk;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;

public final class Threat {
  public static String lookup(String url, String key) throws Exception {
    if (!Risk.validUrl(url)) return "Invalid HTTP/HTTPS URL.";
    if (key.trim().isEmpty()) return "Enter your own Web Risk API key.";
    String endpoint =
        "https://webrisk.googleapis.com/v1/uris:search?threatTypes=MALWARE&threatTypes=SOCIAL_ENGINEERING&threatTypes=UNWANTED_SOFTWARE&uri="
            + URLEncoder.encode(url, "UTF-8")
            + "&key="
            + URLEncoder.encode(key, "UTF-8");
    HttpsURLConnection conn = (HttpsURLConnection) new URL(endpoint).openConnection();
    conn.setConnectTimeout(10000);
    conn.setReadTimeout(10000);
    conn.setInstanceFollowRedirects(false);
    try {
      int status = conn.getResponseCode();
      if (status != 200) return parseResponse(status, "");
      ByteArrayOutputStream b = new ByteArrayOutputStream();
      try (InputStream is = conn.getInputStream()) {
        byte[] buffer = new byte[4096];
        int n;
        while ((n = is.read(buffer)) != -1) {
          if (b.size() + n > 131072) throw new java.io.IOException("Oversized response");
          b.write(buffer, 0, n);
        }
      }
      return parseResponse(status, new String(b.toByteArray(), StandardCharsets.UTF_8));
    } finally {
      conn.disconnect();
    }
  }

  public static String parseResponse(int status, String body) {
    if (status != 200)
      return "Lookup failed (HTTP "
          + status
          + "). Verify API key, billing, API access and connectivity. No verdict.";
    try {
      JSONObject response = new JSONObject(body);
      if (response.has("threat")) {
        org.json.JSONArray types = response.getJSONObject("threat").optJSONArray("threatTypes");
        if (types != null && types.length() > 0)
          return "Threat list match: " + types + ". Avoid opening the link.";
      }
      if (response.length() == 0)
        return "No matching threat reported by Web Risk. This does not guarantee safety.";
    } catch (Exception ignored) {
    }
    return "Unexpected provider response; no verdict.";
  }
}
