package com.mobileshield.audit.hardware;

import static com.mobileshield.audit.core.Audit.*;

import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.*;
import android.location.LocationManager;
import android.net.wifi.WifiManager;
import com.mobileshield.audit.core.*;

public final class HardwareScanner implements ScanModule {
  private final Context c;
  private final PackageManager pm;

  public HardwareScanner(Context context) {
    c = context;
    pm = context.getPackageManager();
  }

  @Override
  public String category() {
    return "Hardware";
  }

  @Override
  public void scan(ScanContext s) {
    String h = "Hardware";
    for (String[] pair :
        new String[][] {
          {"Camera", PackageManager.FEATURE_CAMERA_ANY},
          {"Microphone", PackageManager.FEATURE_MICROPHONE},
          {"GPS", PackageManager.FEATURE_LOCATION_GPS},
          {"Bluetooth", PackageManager.FEATURE_BLUETOOTH},
          {"NFC", PackageManager.FEATURE_NFC},
          {"Fingerprint", PackageManager.FEATURE_FINGERPRINT}
        }) {
      s.add(
          h,
          pair[0],
          INFO,
          HardwareRules.availability(pm.hasSystemFeature(pair[1])),
          "Availability does not imply access or usage.");
    }
    try {
      LocationManager lm = c.getSystemService(LocationManager.class);
      s.add(h, "Location services", INFO, lm.isLocationEnabled() ? "Enabled" : "Disabled", "");
    } catch (Exception e) {
      s.unknown(h, "Location services");
    }
    try {
      WifiManager wm = c.getSystemService(WifiManager.class);
      s.add(h, "Wi-Fi radio", INFO, wm.isWifiEnabled() ? "Enabled" : "Disabled", "");
    } catch (Exception e) {
      s.unknown(h, "Wi-Fi radio");
    }
    try {
      BluetoothManager bm = c.getSystemService(BluetoothManager.class);
      s.add(
          h,
          "Bluetooth radio",
          INFO,
          bm.getAdapter() != null && bm.getAdapter().isEnabled()
              ? "Enabled"
              : "Disabled / unavailable",
          "");
    } catch (Exception e) {
      s.unknown(h, "Bluetooth radio");
    }
    SensorManager sm = c.getSystemService(SensorManager.class);
    for (int t :
        new int[] {
          Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE, Sensor.TYPE_PROXIMITY, Sensor.TYPE_LIGHT
        }) {
      String name =
          t == Sensor.TYPE_ACCELEROMETER
              ? "Accelerometer"
              : t == Sensor.TYPE_GYROSCOPE
                  ? "Gyroscope"
                  : t == Sensor.TYPE_PROXIMITY ? "Proximity" : "Ambient light";
      s.add(
          h,
          name,
          INFO,
          HardwareRules.availability(sm != null && sm.getDefaultSensor(t) != null),
          "No sensor readings collected.");
    }
    s.unknown(h, "Face unlock availability");
  }
}
