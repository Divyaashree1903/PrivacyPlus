package com.mobileshield.audit.ui;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.widget.*;
import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.settings.Palette;

abstract class Screen {
  final UiActivity host;
  final LinearLayout body;
  final Palette palette;
  final int WHITE, MUTED, GREEN, AMBER, GRAY, PANEL;

  Screen(UiActivity host) {
    this.host = host;
    body = host.body;
    palette = host.palette;
    WHITE = host.WHITE;
    MUTED = host.MUTED;
    GREEN = host.GREEN;
    AMBER = host.AMBER;
    GRAY = host.GRAY;
    PANEL = host.PANEL;
  }

  abstract void show();

  int dp(float n) {
    return host.dp(n);
  }

  GradientDrawable shape(int c, int r) {
    return host.shape(c, r);
  }

  RippleDrawable touch(int c, int r) {
    return host.touch(c, r);
  }

  TextView label(String s, int size, int color, boolean bold) {
    return host.label(s, size, color, bold);
  }

  void text(LinearLayout p, String s, int size, int color, boolean bold) {
    host.text(p, s, size, color, bold);
  }

  LinearLayout card(LinearLayout p) {
    return host.card(p);
  }

  void button(LinearLayout p, String s, Runnable r, boolean primary) {
    host.button(p, s, r, primary);
  }

  void title(String s, String sub) {
    host.title(s, sub);
  }

  void render() {
    host.render();
  }

  void startScan() {
    host.startScan();
  }

  boolean ensureScan() {
    return host.ensureScan();
  }

  String score(int n) {
    return host.score(n);
  }

  void finding(LinearLayout p, Audit.Finding f) {
    host.finding(p, f);
  }

  void open(Intent i) {
    host.open(i);
  }

  void toast(String s) {
    host.toast(s);
  }

  void changeAppearance(boolean next) {
    host.changeAppearance(next);
  }
}
