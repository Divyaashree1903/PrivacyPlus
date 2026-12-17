package com.mobileshield.audit.core;

import android.content.Context;
import com.mobileshield.audit.apps.AppsScanner;
import com.mobileshield.audit.device.DeviceScanner;
import com.mobileshield.audit.hardware.HardwareScanner;
import com.mobileshield.audit.network.NetworkScanner;
import com.mobileshield.audit.privacy.PrivacyScanner;
import java.util.Arrays;

/** Android wiring. Privacy is scanned before apps to supply special-access signals. */
public final class AuditRunner {
  public static Audit.Result scan(Context c) {
    Context app = c.getApplicationContext();
    return new ScanEngine(
            Arrays.asList(
                new DeviceScanner(app),
                new PrivacyScanner(app),
                new NetworkScanner(app),
                new HardwareScanner(app),
                new AppsScanner(app)))
        .scan();
  }
}
