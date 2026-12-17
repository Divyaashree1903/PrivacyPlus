package com.mobileshield.audit.settings;

public final class Appearance {
  public static final String PREFERENCES = "appearance";
  public static final String KEY = "light";
  public static final boolean DEFAULT_LIGHT = false;

  public static String action(boolean light) {
    return light ? "Dark" : "Light";
  }
}
