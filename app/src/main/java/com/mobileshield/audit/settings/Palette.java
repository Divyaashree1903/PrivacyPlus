package com.mobileshield.audit.settings;


/** Shared Threat Ops colors. Status colors are distinct from the amber brand. */
public final class Palette {
  public final int background,
      panel,
      secondary,
      border,
      text,
      muted,
      accent,
      accentText,
      onAccent,
      success,
      review,
      unknown,
      track,
      tile;

  private Palette(boolean light) {
    background = light ? 0xfff4f3ef : 0xff141516;
    panel = light ? 0xffffffff : 0xff1e2022;
    secondary = light ? 0xffeae7df : 0xff292c2e;
    border = light ? 0xffdad6cd : 0xff383b3e;
    text = light ? 0xff191a1c : 0xfff5f4f0;
    muted = light ? 0xff55575c : 0xffb6babd;
    accent = 0xffffad32;
    accentText = light ? 0xff8a4600 : 0xffffbd63;
    onAccent = 0xff201500;
    success = light ? 0xff14683f : 0xff81dda9;
    review = light ? 0xff8a4600 : 0xffffbd63;
    unknown = light ? 0xff59616b : 0xffa8b2bc;
    track = light ? 0xffe5ddd0 : 0xff3c3021;
    tile = light ? 0xffffebc9 : 0xff382a17;
  }

  public static Palette of(boolean light) {
    return new Palette(light);
  }

  public static double contrast(int a, int b) {
    double x = luminance(a), y = luminance(b);
    return (Math.max(x, y) + .05) / (Math.min(x, y) + .05);
  }

  private static double luminance(int c) {
    return .2126 * linear((c >> 16) & 255)
        + .7152 * linear((c >> 8) & 255)
        + .0722 * linear(c & 255);
  }

  private static double linear(int component) {
    double s = component / 255.0;
    return s <= .04045 ? s / 12.92 : Math.pow((s + .055) / 1.055, 2.4);
  }
}
