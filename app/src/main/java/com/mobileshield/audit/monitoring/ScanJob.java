package com.mobileshield.audit.monitoring;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import com.mobileshield.audit.MainActivity;
import com.mobileshield.audit.R;
import com.mobileshield.audit.core.Audit;
import com.mobileshield.audit.core.AuditRunner;
import com.mobileshield.audit.privacy.PermissionHistory;
import com.mobileshield.audit.storage.Store;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScanJob extends JobService {
  private static final int ID = 53;
  private final ExecutorService pool = Executors.newSingleThreadExecutor();
  private volatile boolean stopped;

  public static boolean configure(Context c, boolean enabled) {
    JobScheduler js = c.getSystemService(JobScheduler.class);
    if (!enabled) {
      js.cancel(ID);
      return true;
    }
    JobInfo info =
        new JobInfo.Builder(ID, new ComponentName(c, com.mobileshield.audit.ScanJob.class))
            .setPeriodic(MonitoringPolicy.INTERVAL_MS)
            .setRequiresBatteryNotLow(true)
            .setPersisted(true)
            .build();
    return js.schedule(info) == JobScheduler.RESULT_SUCCESS;
  }

  @Override
  public boolean onStartJob(JobParameters params) {
    stopped = false;
    pool.execute(
        () -> {
          boolean retry = false;
          try {
            List<Audit.Result> past = Store.history(this);
            Audit.Result r = AuditRunner.scan(this);
            if (!stopped) {
              Store.save(this, r);
              if (!past.isEmpty()) {
                int changes = PermissionHistory.changes(r, past.get(0)).size();
                if (MonitoringPolicy.shouldAlert(
                    changes, r.count(Audit.WARN), past.get(0).count(Audit.WARN)))
                  notifyReview(changes);
              }
            }
          } catch (Exception e) {
            retry = true;
            android.util.Log.w("MobileShield", "Scheduled scan failed", e);
          }
          if (!stopped) jobFinished(params, retry);
        });
    return true;
  }

  @Override
  public boolean onStopJob(JobParameters p) {
    stopped = true;
    return true;
  }

  @Override
  public void onDestroy() {
    stopped = true;
    pool.shutdownNow();
    super.onDestroy();
  }

  private void notifyReview(int changes) {
    if (Build.VERSION.SDK_INT >= 33
        && checkSelfPermission("android.permission.POST_NOTIFICATIONS")
            != PackageManager.PERMISSION_GRANTED) return;
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(
        new NotificationChannel(
            "reviews", "Security review alerts", NotificationManager.IMPORTANCE_DEFAULT));
    PendingIntent pi =
        PendingIntent.getActivity(
            this,
            0,
            new Intent(this, MainActivity.class),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    nm.notify(
        53,
        new Notification.Builder(this, "reviews")
            .setSmallIcon(R.drawable.shield)
            .setContentTitle("Privacy Plus: Review changes")
            .setContentText(
                changes + " app visibility or permission changes. Open the scan report.")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build());
  }
}
