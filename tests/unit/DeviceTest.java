package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.check;

import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.device.DeviceRules;
import java.util.*;

public class DeviceTest {
  public static void main(String[] args) {
    check(DeviceRules.patchStatus(0).equals(Audit.PASS), "today");
    check(DeviceRules.patchStatus(90).equals(Audit.PASS), "90-day boundary");
    check(DeviceRules.patchStatus(91).equals(Audit.WARN), "stale patch");
    check(DeviceRules.patchStatus(-1).equals(Audit.UNKNOWN), "future date");
    check(
        DeviceRules.rootStatus(Collections.emptyList()).equals(Audit.INFO),
        "no root evidence is not verified safe");
    check(
        DeviceRules.rootStatus(Arrays.asList("test keys")).equals(Audit.WARN),
        "root indicator review");
    System.out.println("PASS: device patch boundaries and root evidence treatment");
  }
}
