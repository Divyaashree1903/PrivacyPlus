package com.mobileshield.audit.tests;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.mobileshield.audit.qr.Qr;

public class QrTest {
  public static void main(String[] args) throws Exception {
    String expected = "https://example.org/audit";
    BitMatrix m = new QRCodeWriter().encode(expected, BarcodeFormat.QR_CODE, 256, 256);
    int[] pixels = new int[256 * 256];
    for (int y = 0; y < 256; y++)
      for (int x = 0; x < 256; x++) pixels[y * 256 + x] = m.get(x, y) ? 0xff000000 : 0xffffffff;
    if (!expected.equals(Qr.decode(256, 256, pixels))) throw new AssertionError("QR decode");
    System.out.println("PASS: generated QR image correctly decoded");
  }
}
