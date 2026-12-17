package com.mobileshield.audit.tests;

import static com.mobileshield.audit.tests.TestData.check;

import com.mobileshield.audit.settings.Appearance;

public class SettingsTest {
  public static void main(String[] args) {
    check(!Appearance.DEFAULT_LIGHT, "dark default");
    check(
        Appearance.action(false).equals("Light") && Appearance.action(true).equals("Dark"),
        "mode switch labels");
    check(
        Appearance.PREFERENCES.equals("appearance") && Appearance.KEY.equals("light"),
        "backward compatible preference keys");
    System.out.println("PASS: appearance defaults, switch action and stored setting compatibility");
  }
}
