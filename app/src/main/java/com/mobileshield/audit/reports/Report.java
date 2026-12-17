package com.mobileshield.audit.reports;

import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import com.mobileshield.audit.core.Audit;
import java.io.OutputStream;
import java.util.*;

public final class Report {
  public static String date(long time) {
    return ReportContent.date(time);
  }

  public static void export(Audit.Result r, OutputStream out) throws Exception {
    export(r, out, false);
  }

  public static void export(Audit.Result r, OutputStream out, boolean summary) throws Exception {
    List<String> lines = summary ? ReportContent.summaryLines(r) : ReportContent.lines(r);
    PdfDocument doc = new PdfDocument();
    Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    text.setTextSize(11);
    text.setColor(Color.rgb(20, 35, 49));
    Paint header = new Paint(Paint.ANTI_ALIAS_FLAG);
    header.setTextSize(20);
    header.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    header.setColor(Color.rgb(14, 99, 84));
    int pageNum = 0, y = 800;
    PdfDocument.Page page = null;
    try {
      for (String line : lines) {
        String remaining = line.isEmpty() ? " " : line;
        do {
          if (y > 780) {
            if (page != null) doc.finishPage(page);
            page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, ++pageNum).create());
            Canvas cv = page.getCanvas();
            cv.drawText(summary ? "Privacy Plus • Summary audit" : "Privacy Plus • Detailed audit",
                36, 41, header);
            cv.drawText("Page " + pageNum, 36, 818, text);
            y = 69;
          }
          int len = Math.max(1, text.breakText(remaining, true, 523, null));
          len = Math.min(len, remaining.length());
          if (len < remaining.length()) {
            int space = remaining.lastIndexOf(' ', len - 1);
            if (space > 0) len = space + 1;
            if (Character.isHighSurrogate(remaining.charAt(len - 1))
                && Character.isLowSurrogate(remaining.charAt(len))) len++;
          }
          String chunk = remaining.substring(0, len);
          page.getCanvas().drawText(chunk, 36, y, text);
          y += 15;
          remaining = remaining.substring(chunk.length());
        } while (!remaining.isEmpty());
        y += 4;
      }
      if (page != null) {
        doc.finishPage(page);
        page = null;
      }
      doc.writeTo(out);
    } finally {
      doc.close();
    }
  }
}
