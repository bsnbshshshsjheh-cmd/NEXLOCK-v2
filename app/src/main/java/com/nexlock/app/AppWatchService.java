
package com.nexlock.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

public class AppWatchService extends AccessibilityService {

    private String lastPackage = "";
    private long lastTrigger = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() !=
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;

        CharSequence name = event.getPackageName();
        if (name == null) return;

        String pkg = name.toString();

        if (pkg.equals(getPackageName())) return;

        SharedPreferences prefs =
                getSharedPreferences("nex", MODE_PRIVATE);

        if (prefs.getString("pin", "").isEmpty()) return;

        if (!prefs.getBoolean(pkg, false)) return;

        String unlocked = prefs.getString("unlocked_package", "");
        long until = prefs.getLong("unlocked_until", 0);

        if (pkg.equals(unlocked) &&
                System.currentTimeMillis() < until) return;

        long now = SystemClock.elapsedRealtime();

        if (pkg.equals(lastPackage) && now - lastTrigger < 1500)
            return;

        lastPackage = pkg;
        lastTrigger = now;

        Intent intent = new Intent(this, LockActivity.class);
        intent.putExtra("locked_package", pkg);
        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                Intent.FLAG_ACTIVITY_NO_ANIMATION
        );

        try {
            startActivity(intent);
        } catch (Exception e) {
            android.util.Log.e("NEXLOCK", "Lock launch failed", e);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
