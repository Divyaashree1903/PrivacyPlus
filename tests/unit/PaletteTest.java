package com.mobileshield.audit.tests;

import com.mobileshield.audit.settings.Palette;

public class PaletteTest {
  public static void main(String[] args) {
    for (boolean light : new boolean[] {false, true}) {
      Palette p = Palette.of(light);
      check(p.text, p.background);
      check(p.text, p.panel);
      check(p.muted, p.panel);
      check(p.muted, p.background);
      check(p.accentText, p.panel);
      check(p.accentText, p.tile);
      check(p.onAccent, p.accent);
      check(p.success, p.panel);
      check(p.review, p.panel);
      check(p.unknown, p.panel);
      check(p.text, p.secondary);
      check(p.muted, p.secondary);
      check(p.success, p.secondary);
      check(p.review, p.secondary);
      check(p.unknown, p.secondary);
    }
    if (Palette.of(true).background == Palette.of(false).background)
      throw new AssertionError("Modes identical");
    System.out.println("PASS: 30 light/dark color contrast checks (>=4.5:1), distinct backgrounds");
  }

  static void check(int a, int b) {
    double c = Palette.contrast(a, b);
    if (c < 4.5)
      throw new AssertionError(
          "Contrast " + Integer.toHexString(a) + " / " + Integer.toHexString(b) + " = " + c);
  }
}
