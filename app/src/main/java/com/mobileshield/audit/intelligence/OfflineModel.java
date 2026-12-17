package com.mobileshield.audit.intelligence;


/**
 * Tiny educational logistic regression model, trained on illustrative review cases. Not trained on
 * real malware. Never changes the rules-based audit score.
 */
public final class OfflineModel {
  private static final double[] W = train();

  private static double sigmoid(double x) {
    return 1 / (1 + Math.exp(-x));
  }

  private static double[] train() {
    // Grant exposure, special access, non-Play installer, label (review priority).
    double[][] examples = {
      {0, 0, 0, 0},
      {.2, 0, 0, 0},
      {.4, 0, 0, 0},
      {0, 0, 1, 0},
      {.6, 1, 0, 1},
      {.8, 0, 1, 1},
      {1, 1, 1, 1},
      {0, 1, 1, 1},
      {1, 0, 0, 1},
      {.2, 1, 0, 0},
      {.4, 1, 1, 1},
      {.6, 0, 0, 0}
    };
    double[] w = new double[4];
    for (int epoch = 0; epoch < 400; epoch++)
      for (double[] e : examples) {
        double diff = e[3] - sigmoid(w[0] + w[1] * e[0] + w[2] * e[1] + w[3] * e[2]);
        w[0] += .05 * diff;
        for (int j = 0; j < 3; j++) w[j + 1] += .05 * diff * e[j];
      }
    return w;
  }

  public static double evaluate(int grants, boolean special, boolean nonPlay) {
    return sigmoid(
        W[0]
            + W[1] * Math.min(1, Math.max(0, grants) / 10.0)
            + W[2] * (special ? 1 : 0)
            + W[3] * (nonPlay ? 1 : 0));
  }
}
