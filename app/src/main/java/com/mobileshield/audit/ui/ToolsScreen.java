package com.mobileshield.audit.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.intelligence.Risk;
import com.mobileshield.audit.threat.Threat;
import java.util.List;

final class ToolsScreen extends Screen {
  ToolsScreen(UiActivity host) {
    super(host);
  }

  private EditText input(LinearLayout p, String hint, boolean secret) {
    EditText e = new EditText(host);
    e.setSingleLine(true);
    e.setHint(hint);
    e.setTextColor(WHITE);
    e.setHintTextColor(MUTED);
    e.setInputType(
        secret
            ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
            : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
    p.addView(e);
    return e;
  }

  @Override
  void show() {
    title("Security toolkit", "Inspect URLs without opening them.");
    LinearLayout c = card(body);
    text(c, "Phishing URL review", 18, WHITE, true);
    EditText url = input(c, "https://example.com", false);
    url.setText(host.importedQr);
    TextView out = label("Enter or paste a URL or decoded QR link.", 14, MUTED, false);
    c.addView(out);
    button(
        c,
        "Import QR code image",
        () -> {
          Intent pick =
              new Intent(Intent.ACTION_OPEN_DOCUMENT)
                  .setType("image/*")
                  .addCategory(Intent.CATEGORY_OPENABLE);
          host.startActivityForResult(pick, 101);
        },
        false);
    button(
        c,
        "Analyze offline",
        () -> {
          String s = url.getText().toString();
          List<String> flags = Risk.urlFlags(s);
          out.setText(
              flags.isEmpty()
                  ? "No configured URL patterns matched. This does not guarantee safety."
                  : String.join("\n• ", flags));
        },
        true);
    text(
        c,
        "Optional Web Risk lookup • sends the full URL to Google; avoid private or token-bearing"
            + " links. Requires your own restricted key; key is not saved.",
        13,
        MUTED,
        false);
    EditText key = input(c, "Web Risk API key (optional)", true);
    if (Build.VERSION.SDK_INT >= 26) key.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    button(
        c,
        "Check online threat lists",
        () -> {
          String s = url.getText().toString().trim(), k = key.getText().toString().trim();
          if (!Risk.validUrl(s) || k.isEmpty()) {
            out.setText("Enter a valid HTTP/HTTPS URL and API key.");
            return;
          }
          new AlertDialog.Builder(host)
              .setTitle("Send URL to Google?")
              .setMessage(
                  "The complete URL will be submitted to Web Risk. Your key may incur usage"
                      + " charges. Continue only if the URL contains no private information.")
              .setNegativeButton("Cancel", null)
              .setPositiveButton(
                  "Check",
                  (d, w) -> {
                    key.setText("");
                    out.setText("Checking threat lists…");
                    host.executor.execute(
                        () -> {
                          String value;
                          try {
                            value = Threat.lookup(s, k);
                          } catch (Exception e) {
                            value = "Online lookup failed. No threat verdict.";
                          }
                          String finalValue = value;
                          host.runOnUiThread(() -> out.setText(finalValue));
                        });
                  })
              .show();
        },
        false);
    LinearLayout ai = card(body);
    text(ai, "AI-assisted review", 18, WHITE, true);
    text(
        ai,
        "Offline educational ML triage is shown in app details. Optionally share a generic,"
            + " redacted audit summary with an AI assistant of your choice. No account key is"
            + " embedded.",
        14,
        MUTED,
        false);
    button(
        ai,
        "Share redacted AI prompt",
        () -> {
          if (host.result == null) {
            toast("Run a scan first");
            return;
          }
          StringBuilder prompt =
              new StringBuilder(
                  "Explain these Android audit findings and suggest safe user actions. Do not treat"
                      + " this as malware evidence. Unknown checks are unverified.\n");
          for (Audit.Finding f : host.result.findings)
            if (Audit.WARN.equals(f.status) || Audit.UNKNOWN.equals(f.status))
              prompt
                  .append(f.category)
                  .append(" / ")
                  .append(f.title)
                  .append(": ")
                  .append(f.status)
                  .append("\n");
          new AlertDialog.Builder(host)
              .setTitle("Share with an external app?")
              .setMessage(prompt.toString())
              .setNegativeButton("Cancel", null)
              .setPositiveButton(
                  "Choose app",
                  (d, w) ->
                      open(
                          Intent.createChooser(
                              new Intent(Intent.ACTION_SEND)
                                  .setType("text/plain")
                                  .putExtra(Intent.EXTRA_TEXT, prompt.toString()),
                              "Share redacted prompt")))
              .show();
        },
        false);
  }
}
