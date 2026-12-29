package com.nexlock.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;
import android.os.SystemClock;

public class AppWatchService extends AccessibilityService {
    private String lastLaunchPackage="";
    private long lastLaunchTime=0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if(event==null || event.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence value=event.getPackageName();
        if(value==null)return;
        String pkg=value.toString();

        if(pkg.equals(getPackageName()) || pkg.equals("com.android.systemui")) return;

        android.content.SharedPreferences prefs=getSharedPreferences("nex",MODE_PRIVATE);

        String unlocked=prefs.getString("unlocked_package","");
        long until=prefs.getLong("unlocked_until",0L);

        // Leaving the temporarily unlocked app clears its one-session allowance.
        if(!unlocked.isEmpty() && !pkg.equals(unlocked)) {
            prefs.edit().remove("unlocked_package").remove("unlocked_until").apply();
            unlocked="";
        }

        if(pkg.equals(unlocked) && System.currentTimeMillis()<until) return;
        if(prefs.getString("pin","").isEmpty()) return;
        if(!prefs.getBoolean(pkg,false)) return;

        long now=SystemClock.elapsedRealtime();
        if(pkg.equals(lastLaunchPackage) && now-lastLaunchTime<1800) return;

        lastLaunchPackage=pkg;
        lastLaunchTime=now;

        Intent lock=new Intent(this,LockActivity.class);
        lock.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        lock.putExtra("locked_package",pkg);
        try { startActivity(lock); } catch(Exception ignored) {}
    }

    @Override public void onInterrupt() {}
}
