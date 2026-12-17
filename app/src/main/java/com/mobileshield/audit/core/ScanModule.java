package com.mobileshield.audit.core;

public interface ScanModule {
  String category();

  void scan(ScanContext context);
}
