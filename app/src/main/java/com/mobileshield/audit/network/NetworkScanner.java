package com.mobileshield.audit.network;

import static com.mobileshield.audit.core.Audit.*;

import android.content.Context;
import android.net.*;
import android.net.wifi.*;
import android.os.Build;
import com.mobileshield.audit.core.*;

public final class NetworkScanner implements ScanModule {
  private final Context c;

  public NetworkScanner(Context context) {
    c = context;
  }

  @Override
  public String category() {
    return "Network";
  }

  @Override
  public void scan(ScanContext s) {
    String n = "Network";
    try {
      ConnectivityManager cm = c.getSystemService(ConnectivityManager.class);
      Network active = cm.getActiveNetwork();
      NetworkCapabilities cap = cm.getNetworkCapabilities(active);
      if (cap == null) {
        s.unknown(n, "Active connection");
        return;
      }
      boolean validated = cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
      s.add(
          n,
          "Internet connectivity",
          INFO,
          validated ? "Android reports validated internet" : "Internet not validated by Android",
          "Check your network.");
      s.add(
          n,
          "VPN",
          INFO,
          cap.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
              ? "Active VPN transport detected"
              : "No VPN transport on active network",
          "A VPN may help on untrusted networks; not mandatory.");
      LinkProperties lp = cm.getLinkProperties(active);
      if (lp == null) {
        s.unknown(n, "Proxy configuration");
        s.unknown(n, "Private DNS");
      } else {
        s.add(
            n,
            "Proxy configuration",
            INFO,
            lp.getHttpProxy() == null ? "No active HTTP proxy" : "HTTP proxy configured",
            "Review unfamiliar proxy settings.");
        s.add(
            n,
            "Private DNS",
            INFO,
            lp.isPrivateDnsActive()
                ? "Android reports private DNS active"
                : "Private DNS not active",
            "Review Private DNS settings.");
      }
      if (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
        if (Build.VERSION.SDK_INT >= 31) {
          WifiManager wm = c.getSystemService(WifiManager.class);
          WifiInfo info = wm.getConnectionInfo();
          int type = info.getCurrentSecurityType();
          if (NetworkRules.wifiStatus(type).equals(UNKNOWN)) s.unknown(n, "Wi-Fi encryption");
          else
            s.check(
                n,
                "Wi-Fi encryption",
                NetworkRules.wifiStatus(type).equals(PASS),
                "Reported Wi-Fi security type: "
                    + type
                    + (type == 0 ? " (open)" : type == 1 ? " (WEP)" : ""),
                "Avoid open or WEP Wi-Fi; use a trusted encrypted network.");
        } else s.unknown(n, "Wi-Fi encryption");
      } else
        s.add(n, "Wi-Fi encryption", INFO, "Active network is not directly reported as Wi-Fi.", "");
    } catch (Exception e) {
      s.unknown(n, "Network configuration");
    }
    s.add(
        n,
        "Network inspection",
        INFO,
        "This scan checks settings, not other apps' traffic or certificates.",
        "");
  }
}
