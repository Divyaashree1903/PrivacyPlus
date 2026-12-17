package com.mobileshield.audit.tests;

import com.mobileshield.audit.intelligence.OfflineModel;

public class ModelTest {
  public static void main(String[] args) {
    double low = OfflineModel.evaluate(0, false, false),
        high = OfflineModel.evaluate(10, true, true);
    if (!(low >= 0 && low < .5 && high > .5 && high <= 1 && high > low))
      throw new AssertionError("model triage ordering");
    if (OfflineModel.evaluate(100, true, true) != high)
      throw new AssertionError("feature clipping");
    System.out.println("PASS: offline model bounds, ordering and clipping");
  }
}
