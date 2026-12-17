package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.check;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.network.NetworkRules;

public class NetworkTest {
  public static void main(String[] args) {
    check(NetworkRules.wifiStatus(0).equals(Audit.WARN), "open Wi-Fi");
    check(NetworkRules.wifiStatus(1).equals(Audit.WARN), "WEP");
    for (int type = 2; type <= 6; type++)
      check(NetworkRules.wifiStatus(type).equals(Audit.PASS), "recognized encryption type " + type);
    check(NetworkRules.wifiStatus(-1).equals(Audit.UNKNOWN), "unavailable");
    check(NetworkRules.wifiStatus(99).equals(Audit.UNKNOWN), "unrecognized type");
    System.out.println("PASS: network security classifications and unknown cases");
  }
}
