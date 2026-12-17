package com.mobileshield.audit.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.mobileshield.audit.R;
import com.mobileshield.audit.core.*;
import com.mobileshield.audit.qr.Qr;
import com.mobileshield.audit.reports.Report;
import com.mobileshield.audit.settings.*;
import com.mobileshield.audit.storage.Store;
import java.util.List;
import java.util.concurrent.*;

public class UiActivity extends Activity {
  Palette palette;
  boolean light;
  int BG, PANEL, LINE, WHITE, MUTED, GREEN, AMBER, GRAY;
  private HorizontalScrollView navScroll;
  private static final String[] NAV = {
    "Dashboard", "Audit", "Apps", "Privacy", "Tools", "Reports", "Settings"
  };
  private LinearLayout root, nav;
  LinearLayout body;
  private ScrollView scroll;
  int tab = 0;
  Audit.Result result, exportResult;
  final ExecutorService executor = Executors.newSingleThreadExecutor();
  boolean scanning = false;
  String appFilter = "All apps";
  String search = "";
  String importedQr = "";
  String auditCategory = "All";

  @Override
  public void onCreate(Bundle state) {
    light =
        getSharedPreferences(Appearance.PREFERENCES, MODE_PRIVATE)
            .getBoolean(Appearance.KEY, Appearance.DEFAULT_LIGHT);
    palette = Palette.of(light);
    BG = palette.background;
    PANEL = palette.panel;
    LINE = palette.border;
    WHITE = palette.text;
    MUTED = palette.muted;
    GREEN = palette.success;
    AMBER = palette.review;
    GRAY = palette.unknown;
    setTheme(light ? R.style.AppThemeLight : R.style.AppTheme);
    super.onCreate(state);
    if (state != null) {
      tab = state.getInt("tab", 0);
      search = state.getString("search", "");
      appFilter = state.getString("appFilter", "All apps");
      auditCategory = state.getString("auditCategory", "All");
    }
    getWindow().setStatusBarColor(BG);
    getWindow().setNavigationBarColor(BG);
    root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setBackgroundColor(BG);
    root.setOnApplyWindowInsetsListener(
        (v, insets) -> {
          if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets i =
                insets.getInsets(
                    WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout()
                        | WindowInsets.Type.ime());
            v.setPadding(i.left, i.top, i.right, i.bottom);
          } else
            v.setPadding(
                insets.getSystemWindowInsetLeft(),
                insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom());
          return insets;
        });
    setContentView(root);
    // The decor view must exist before requesting its insets controller.
    if (Build.VERSION.SDK_INT >= 30) {
      WindowInsetsController w = getWindow().getDecorView().getWindowInsetsController();
      int mask =
          WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
              | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
      if (w != null) w.setSystemBarsAppearance(light ? mask : 0, mask);
    } else
      getWindow()
          .getDecorView()
          .setSystemUiVisibility(
              light
                  ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                  : 0);
    root.requestApplyInsets();
    LinearLayout head = new LinearLayout(this);
    head.setPadding(dp(18), dp(14), dp(18), dp(10));
    head.setGravity(Gravity.CENTER_VERTICAL);
    root.addView(head);
    ImageView icon = new ImageView(this);
    icon.setImageResource(R.drawable.shield);
    head.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
    LinearLayout brand = new LinearLayout(this);
    brand.setOrientation(1);
    brand.setPadding(dp(10), 0, 0, 0);
    head.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
    brand.addView(label("PrivacyPlus", 23, WHITE, true));
    brand.addView(label("Device security auditor", 12, MUTED, false));
    TextView mode = label(Appearance.action(light), 13, palette.accentText, true);
    mode.setGravity(Gravity.CENTER);
    mode.setPadding(dp(13), 0, dp(13), 0);
    mode.setBackground(touch(palette.tile, 10));
    mode.setContentDescription("Switch to " + (light ? "dark" : "light") + " mode");
    head.addView(mode, new LinearLayout.LayoutParams(-2, dp(48)));
    mode.setOnClickListener(v -> changeAppearance(!light));
    navScroll = new HorizontalScrollView(this);
    navScroll.setHorizontalScrollBarEnabled(true);
    navScroll.setFillViewport(false);
    root.addView(navScroll);
    nav = new LinearLayout(this);
    nav.setPadding(dp(12), 0, dp(12), dp(7));
    navScroll.addView(nav);
    scroll = new ScrollView(this);
    scroll.setFillViewport(true);
    root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    body = new LinearLayout(this);
    body.setOrientation(1);
    body.setPadding(dp(16), dp(12), dp(16), dp(26));
    scroll.addView(body);
    List<Audit.Result> past = Store.history(this);
    if (!past.isEmpty()) result = past.get(0);
    if (state != null && state.containsKey("selectedTime"))
      for (Audit.Result x : past) if (x.time == state.getLong("selectedTime")) result = x;
    if (state != null && state.containsKey("exportTime"))
      for (Audit.Result x : past) if (x.time == state.getLong("exportTime")) exportResult = x;
    render();
  }

  @Override
  protected void onSaveInstanceState(Bundle b) {
    b.putInt("tab", tab);
    b.putString("search", search);
    b.putString("appFilter", appFilter);
    b.putString("auditCategory", auditCategory);
    if (result != null) b.putLong("selectedTime", result.time);
    if (exportResult != null) b.putLong("exportTime", exportResult.time);
    super.onSaveInstanceState(b);
  }

  @Override
  protected void onDestroy() {
    executor.shutdown();
    super.onDestroy();
  }

  int dp(float n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  GradientDrawable shape(int bg, int radius) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(bg);
    g.setCornerRadius(dp(radius));
    return g;
  }

  private GradientDrawable outline(int bg, int radius) {
    GradientDrawable g = shape(bg, radius);
    g.setStroke(dp(1), LINE);
    return g;
  }

  RippleDrawable touch(int bg, int radius) {
    return new RippleDrawable(
        ColorStateList.valueOf(light ? 0x18000000 : 0x30ffffff), shape(bg, radius), null);
  }

  void changeAppearance(boolean next) {
    if (next == light) return;
    if (scanning) {
      toast("Wait for the active scan to finish.");
      return;
    }
    getSharedPreferences(Appearance.PREFERENCES, MODE_PRIVATE)
        .edit()
        .putBoolean(Appearance.KEY, next)
        .apply();
    recreate();
  }

  TextView label(String s, int size, int color, boolean bold) {
    TextView t = new TextView(this);
    t.setText(s);
    t.setTextSize(size);
    t.setTextColor(color);
    t.setGravity(Gravity.START);
    if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
    return t;
  }

  void text(LinearLayout target, String s, int size, int color, boolean bold) {
    TextView t = label(s, size, color, bold);
    t.setPadding(0, 0, 0, dp(6));
    target.addView(t);
  }

  LinearLayout card(LinearLayout target) {
    LinearLayout c = new LinearLayout(this);
    c.setOrientation(1);
    c.setPadding(dp(15), dp(14), dp(15), dp(14));
    c.setBackground(outline(PANEL, 12));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.bottomMargin = dp(12);
    target.addView(c, p);
    return c;
  }

  void button(LinearLayout target, String title, Runnable click, boolean primary) {
    Button b = new Button(this);
    b.setText(title);
    b.setTextSize(14);
    b.setAllCaps(false);
    b.setTextColor(primary ? palette.onAccent : WHITE);
    b.setBackground(touch(primary ? palette.accent : palette.secondary, 10));
    b.setPadding(dp(12), dp(10), dp(12), dp(10));
    b.setMinHeight(dp(48));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
    lp.topMargin = dp(5);
    lp.bottomMargin = dp(5);
    target.addView(b, lp);
    b.setOnClickListener(v -> click.run());
  }

  void title(String s, String subtitle) {
    text(body, s, 26, WHITE, true);
    text(body, subtitle, 14, MUTED, false);
  }

  void render() {
    if (isDestroyed()) return;
    nav.removeAllViews();
    for (int j = 0; j < NAV.length; j++) {
      final int i = j;
      boolean active = j == tab;
      TextView t = label(NAV[j], 14, active ? palette.onAccent : MUTED, true);
      t.setGravity(Gravity.CENTER);
      t.setPadding(dp(14), dp(12), dp(14), dp(12));
      t.setMinHeight(dp(48));
      t.setBackground(touch(active ? palette.accent : PANEL, 10));
      t.setSelected(active);
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
      p.rightMargin = dp(6);
      nav.addView(t, p);
      t.setOnClickListener(
          v -> {
            tab = i;
            if (i == 1) auditCategory = "All";
            render();
          });
    }
    navScroll.post(
        () -> {
          if (tab < nav.getChildCount()) {
            View selected = nav.getChildAt(tab);
            int left = selected.getLeft(), right = selected.getRight();
            if (left < navScroll.getScrollX()) navScroll.smoothScrollTo(left, 0);
            else if (right > navScroll.getScrollX() + navScroll.getWidth())
              navScroll.smoothScrollTo(right - navScroll.getWidth(), 0);
          }
        });
    body.removeAllViews();
    scroll.scrollTo(0, 0);
    switch (tab) {
      case 0:
        new DashboardScreen(this).show();
        break;
      case 1:
        new AuditScreen(this).show();
        break;
      case 2:
        new AppsScreen(this).show();
        break;
      case 3:
        new PrivacyScreen(this).show();
        break;
      case 4:
        new ToolsScreen(this).show();
        break;
      case 5:
        new ReportsScreen(this).show();
        break;
      case 6:
        new SettingsScreen(this).show();
        break;
    }
  }

  String score(int n) {
    return n < 0 ? "—" : String.valueOf(n);
  }

  boolean ensureScan() {
    if (result != null) return true;
    text(body, "No scan saved yet.", 16, MUTED, false);
    button(body, "Start device scan", this::startScan, true);
    return false;
  }

  void startScan() {
    if (scanning) return;
    scanning = true;
    tab = 0;
    render();
    executor.execute(
        () -> {
          try {
            Audit.Result r = AuditRunner.scan(this);
            Store.save(this, r);
            runOnUiThread(
                () -> {
                  result = r;
                  scanning = false;
                  render();
                  toast("Audit saved");
                });
          } catch (Exception e) {
            runOnUiThread(
                () -> {
                  scanning = false;
                  render();
                  toast("Scan failed; no result saved.");
                });
          }
        });
  }

  void finding(LinearLayout target, Audit.Finding f) {
    LinearLayout c = card(target);
    int color = f.status.equals(Audit.PASS) ? GREEN : f.status.equals(Audit.WARN) ? AMBER : GRAY;
    text(c, f.status, 11, color, true);
    text(c, f.title, 17, WHITE, true);
    text(c, f.detail, 14, MUTED, false);
    if (!f.fix.isEmpty()) text(c, "Action: " + f.fix, 13, WHITE, false);
  }

  @Override
  protected void onActivityResult(int request, int code, Intent data) {
    super.onActivityResult(request, code, data);
    if (request == 101 && code == RESULT_OK && data != null && data.getData() != null) {
      decodeQr(data.getData());
      return;
    }
    if ((request == 100 || request == 102) && code == RESULT_OK && data != null
        && data.getData() != null && exportResult != null) {
      Audit.Result r = exportResult;
      Uri uri = data.getData();
      executor.execute(
          () -> {
            try (java.io.OutputStream out = getContentResolver().openOutputStream(uri)) {
              if (out == null) throw new Exception();
              Report.export(r, out, request == 102);
              runOnUiThread(() -> toast("PDF exported"));
            } catch (Exception e) {
              runOnUiThread(() -> toast("PDF export failed"));
            }
          });
    }
  }

  private void decodeQr(Uri uri) {
    executor.execute(
        () -> {
          try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (java.io.InputStream in = getContentResolver().openInputStream(uri)) {
              BitmapFactory.decodeStream(in, null, o);
            }
            if (o.outWidth <= 0 || o.outHeight <= 0) throw new IllegalArgumentException();
            o.inSampleSize = 1;
            while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > 1600) o.inSampleSize *= 2;
            o.inJustDecodeBounds = false;
            Bitmap b;
            try (java.io.InputStream in = getContentResolver().openInputStream(uri)) {
              b = BitmapFactory.decodeStream(in, null, o);
            }
            if (b == null) throw new IllegalArgumentException();
            int w = b.getWidth(), h = b.getHeight();
            int[] pixels = new int[w * h];
            b.getPixels(pixels, 0, w, 0, 0, w, h);
            b.recycle();
            String decoded = Qr.decode(w, h, pixels);
            runOnUiThread(
                () -> {
                  importedQr = decoded;
                  tab = 4;
                  render();
                  toast("QR decoded. Nothing was opened.");
                });
          } catch (Exception e) {
            runOnUiThread(() -> toast("Could not decode QR. Try a clear, cropped QR image."));
          }
        });
  }

  void open(Intent i) {
    try {
      startActivity(i);
    } catch (Exception e) {
      toast("No compatible app or settings page available");
    }
  }

  void toast(String s) {
    Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
  }
}
