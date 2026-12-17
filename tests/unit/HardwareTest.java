package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.check;

import com.mobileshield.audit.hardware.HardwareRules;

public class HardwareTest {
  public static void main(String[] args) {
    check(
        HardwareRules.availability(true).equals("Hardware reported available"),
        "reported available");
    check(
        HardwareRules.availability(false).equals("Hardware not reported"),
        "missing hardware is not a security failure");
    System.out.println("PASS: hardware availability labels");
  }
}
